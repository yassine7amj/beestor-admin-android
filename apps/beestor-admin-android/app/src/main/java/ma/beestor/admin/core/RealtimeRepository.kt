package ma.beestor.admin.core

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import ma.beestor.admin.model.Advanced
import ma.beestor.admin.model.Coupon
import ma.beestor.admin.model.Message
import ma.beestor.admin.model.Order
import ma.beestor.admin.model.OrderItem
import ma.beestor.admin.model.Product
import ma.beestor.admin.model.StaffMember
import ma.beestor.admin.model.StoreSettings
import ma.beestor.admin.model.Subscriber

/**
 * Live bridge to the same Realtime Database the website uses.
 *
 * It mirrors the website's bindAll(): listeners on the protected nodes are
 * (re)attached after every successful sign-in, because the RTDB security rules
 * reject an unauthenticated listener with permission_denied and Firebase does
 * not restart a rejected listener on its own. Re-binding after login is what
 * makes the staff registry (and therefore the resolved role) actually arrive.
 */
class RealtimeRepository {

    private val db: FirebaseDatabase get() = FirebaseDatabase.getInstance()
    private val attached = mutableListOf<Pair<DatabaseReference, ValueEventListener>>()

    interface Listener {
        fun onStaff(map: Map<String, StaffMember>)
        fun onProducts(list: List<Product>)
        fun onOrders(list: List<Order>)
        fun onMessages(list: List<Message>)
        fun onSubscribers(list: List<Subscriber>)
        fun onCoupons(list: List<Coupon>)
        fun onSettings(value: StoreSettings)
        fun onAdvanced(value: Advanced)
    }

    /** Attaches (or re-attaches) every listener. Safe to call repeatedly. */
    fun bind(listener: Listener) {
        unbind()

        listen("staff/main") { snap ->
            val out = LinkedHashMap<String, StaffMember>()
            snap.children.forEach { c ->
                val uid = c.key ?: return@forEach
                out[uid] = StaffMember(
                    uid = uid,
                    name = c.str("name"),
                    email = c.str("email"),
                    role = c.str("role").ifEmpty { "staff" },
                    on = c.child("on").let { if (it.exists()) it.getValue(Boolean::class.java) ?: true else true },
                    added = c.lng("added"),
                )
            }
            listener.onStaff(out)
        }

        listen("products") { snap ->
            listener.onProducts(snap.children.map { c ->
                Product(
                    id = c.key ?: "",
                    name = c.str("n"),
                    category = c.str("c"),
                    icon = c.str("i").ifEmpty { c.str("img") },
                    img = c.str("img"),
                    price = c.dbl("p"),
                    oldPrice = c.dbl("o"),
                    stock = c.lng("st").toInt(),
                    tag = c.str("t"),
                    description = c.str("d"),
                    hidden = c.child("hid").let { if (it.exists()) it.getValue(Boolean::class.java) ?: false else false },
                )
            })
        }

        listen("orders") { snap ->
            listener.onOrders(snap.children.map { c ->
                Order(
                    id = c.str("code").ifEmpty { c.key ?: "" },
                    ts = c.lng("ts"),
                    customer = c.str("n"),
                    phone = c.str("p"),
                    city = c.str("c"),
                    address = c.str("a"),
                    items = c.child("items").children.map { i ->
                        OrderItem(
                            id = i.str("id"),
                            name = i.str("n"),
                            price = i.dbl("p"),
                            qty = i.lng("q").toInt().coerceAtLeast(1),
                        )
                    },
                    subtotal = c.dbl("s"),
                    shipping = c.dbl("sh"),
                    discount = c.dbl("dc"),
                    total = c.dbl("t"),
                    coupon = c.str("cp"),
                    status = c.str("st").ifEmpty { "new" },
                    payment = c.str("pay").ifEmpty { "cod" },
                )
            }.sortedByDescending { it.ts })
        }

        listen("messages") { snap ->
            listener.onMessages(snap.children.map { c ->
                Message(
                    id = c.key ?: "",
                    name = c.str("n"),
                    email = c.str("e"),
                    text = c.str("m"),
                    ts = c.lng("ts"),
                    read = c.child("rd").let { if (it.exists()) it.getValue(Boolean::class.java) ?: false else false },
                )
            }.sortedByDescending { it.ts })
        }

        listen("subscribers") { snap ->
            listener.onSubscribers(snap.children.map { c ->
                Subscriber(
                    email = c.str("email").ifEmpty { c.key ?: "" },
                    ts = c.lng("ts"),
                )
            }.sortedByDescending { it.ts })
        }

        listen("coupons") { snap ->
            listener.onCoupons(snap.children.map { c ->
                Coupon(
                    code = c.str("c").ifEmpty { c.key ?: "" },
                    percent = c.lng("pct").toInt(),
                    on = c.child("on").let { if (it.exists()) it.getValue(Boolean::class.java) ?: true else true },
                )
            })
        }

        listen("settings/main") { snap ->
            listener.onSettings(
                StoreSettings(
                    email = snap.str("email"),
                    phone = snap.str("phone"),
                    whats = snap.str("whats"),
                    freeOver = snap.lng("freeOver").toInt(),
                    ship = snap.lng("ship").toInt(),
                    maint = snap.child("maint").let { if (it.exists()) it.getValue(Boolean::class.java) ?: false else false },
                )
            )
        }

        listen("advanced/main") { snap ->
            listener.onAdvanced(
                Advanced(
                    notifyUrl = snap.str("notifyUrl"),
                    storeName = snap.str("storeName").ifEmpty { "Beestor" },
                    storeDesc = snap.str("storeDesc"),
                    instagram = snap.str("instagram"),
                    tiktok = snap.str("tiktok"),
                    maintMsg = snap.str("maintMsg"),
                    maintUntil = snap.str("maintUntil"),
                    lowStock = snap.lng("lowStock").toInt().let { if (it == 0) 5 else it },
                    announcement = snap.str("announcement"),
                    minAppVersionCode = snap.lng("minAppVersionCode").toInt(),
                )
            )
        }
    }

    /** Detaches every listener (called on sign-out so nothing leaks across users). */
    fun unbind() {
        attached.forEach { (ref, l) -> runCatching { ref.removeEventListener(l) } }
        attached.clear()
    }

    // ---- writes (owner/manager actions) ----

    fun setOrderStatus(code: String, status: String) {
        db.getReference("orders").child(sanitize(code)).child("st").setValue(status)
    }

    fun setProductHidden(productId: String, hidden: Boolean) {
        db.getReference("products").child(sanitize(productId)).child("hid").setValue(hidden)
    }

    fun setProductStock(productId: String, stock: Int) {
        db.getReference("products").child(sanitize(productId)).child("st").setValue(stock)
    }

    fun setProductPrice(productId: String, price: Double) {
        db.getReference("products").child(sanitize(productId)).child("p").setValue(price)
    }

    fun markMessageRead(id: String, read: Boolean) {
        db.getReference("messages").child(sanitize(id)).child("rd").setValue(read)
    }

    fun deleteMessage(id: String) {
        db.getReference("messages").child(sanitize(id)).removeValue()
    }

    fun saveStaff(uid: String, member: StaffMember) {
        db.getReference("staff/main").child(uid).setValue(
            mapOf(
                "name" to member.name,
                "email" to member.email,
                "role" to member.role,
                "on" to member.on,
                "added" to (member.added.takeIf { it > 0 } ?: System.currentTimeMillis()),
            )
        )
    }

    fun deleteStaff(uid: String) {
        db.getReference("staff/main").child(uid).removeValue()
    }

    fun saveSettings(settings: StoreSettings) {
        db.getReference("settings/main").setValue(
            mapOf(
                "email" to settings.email,
                "phone" to settings.phone,
                "whats" to settings.whats,
                "freeOver" to settings.freeOver,
                "ship" to settings.ship,
                "maint" to settings.maint,
            )
        )
    }

    fun saveAdvanced(advanced: Advanced) {
        db.getReference("advanced/main").setValue(
            mapOf(
                "notifyUrl" to advanced.notifyUrl,
                "storeName" to advanced.storeName,
                "storeDesc" to advanced.storeDesc,
                "instagram" to advanced.instagram,
                "tiktok" to advanced.tiktok,
                "maintMsg" to advanced.maintMsg,
                "maintUntil" to advanced.maintUntil,
                "lowStock" to advanced.lowStock,
                "announcement" to advanced.announcement,
                "minAppVersionCode" to advanced.minAppVersionCode,
            )
        )
    }

    // ---- helpers ----

    private fun listen(path: String, onData: (DataSnapshot) -> Unit) {
        val ref = db.getReference(path)
        val l = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) = onData(snapshot)
            override fun onCancelled(error: DatabaseError) { /* permission_denied before login; re-bound after */ }
        }
        ref.addValueEventListener(l)
        attached += ref to l
    }

    private fun DataSnapshot.str(key: String): String =
        child(key).getValue(String::class.java) ?: ""

    private fun DataSnapshot.lng(key: String): Long =
        child(key).getValue(Long::class.java)
            ?: (child(key).getValue(Double::class.java)?.toLong() ?: 0L)

    private fun DataSnapshot.dbl(key: String): Double =
        child(key).getValue(Double::class.java)
            ?: (child(key).getValue(Long::class.java)?.toDouble() ?: 0.0)

    companion object {
        /** RTDB keys cannot contain . # $ / [ ] — same rule as the website. */
        fun sanitize(k: String): String = k.replace(Regex("[.#$/\\[\\]]"), "_")
    }
}
