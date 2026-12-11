package ma.beestor.admin.model

/** Access level resolved from the staff registry in the Realtime Database. */
enum class Role(val label: String) {
    OWNER("مالك"),
    MANAGER("مدير"),
    STAFF("موظف"),
    NONE(""),
}

/** Order lifecycle, mirrors the website's STS list. */
object OrderStatus {
    const val NEW = "new"
    const val CONFIRMED = "confirmed"
    const val SHIPPED = "shipped"
    const val DELIVERED = "delivered"
    const val CANCELLED = "cancelled"
    val ALL = listOf(NEW, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
    fun label(s: String): String = when (s) {
        NEW -> "جديد"
        CONFIRMED -> "مؤكد"
        SHIPPED -> "تم الشحن"
        DELIVERED -> "تم التسليم"
        CANCELLED -> "ملغى"
        else -> s
    }
}

data class StaffMember(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "staff",
    val on: Boolean = true,
    val added: Long = 0L,
)

/** Product node stores short keys: n,c,i,img,p,o,t,d,st,hid. */
data class Product(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val icon: String = "",
    val img: String = "",
    val price: Double = 0.0,
    val oldPrice: Double = 0.0,
    val stock: Int = 0,
    val tag: String = "",
    val description: String = "",
    val hidden: Boolean = false,
)

data class OrderItem(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val qty: Int = 1,
)

/** Order node keys: code,ts,n,p,c,a,pay,items,s,sh,dc,t,cp,st. */
data class Order(
    val id: String = "",
    val ts: Long = 0L,
    val customer: String = "",
    val phone: String = "",
    val city: String = "",
    val address: String = "",
    val items: List<OrderItem> = emptyList(),
    val subtotal: Double = 0.0,
    val shipping: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double = 0.0,
    val coupon: String = "",
    val status: String = OrderStatus.NEW,
    val payment: String = "cod",
)

/** Message node keys: n,e,m,ts,rd. */
data class Message(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val text: String = "",
    val ts: Long = 0L,
    val read: Boolean = false,
)

data class Subscriber(
    val email: String = "",
    val ts: Long = 0L,
)

/** Coupon node keys: c (code), pct (percent), on. */
data class Coupon(
    val code: String = "",
    val percent: Int = 0,
    val on: Boolean = true,
)

/** Settings node keys: freeOver, ship, email, phone, whats, maint. */
data class StoreSettings(
    val email: String = "",
    val phone: String = "",
    val whats: String = "",
    val freeOver: Int = 300,
    val ship: Int = 30,
    val maint: Boolean = false,
)

/**
 * Advanced node keys. Two fields are the app's "instant update" channel:
 * [announcement] shows a live banner in the app and [minAppVersionCode]
 * forces a mandatory APK update — both editable from the website with no
 * app release.
 */
data class Advanced(
    val notifyUrl: String = "",
    val storeName: String = "Beestor",
    val storeDesc: String = "",
    val instagram: String = "",
    val tiktok: String = "",
    val maintMsg: String = "",
    val maintUntil: String = "",
    val lowStock: Int = 5,
    val announcement: String = "",
    val minAppVersionCode: Int = 0,
)
