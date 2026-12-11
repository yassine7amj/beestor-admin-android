package ma.beestor.admin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ma.beestor.admin.BuildConfig
import ma.beestor.admin.core.AuthRepository
import ma.beestor.admin.core.FirebaseInit
import ma.beestor.admin.core.RealtimeRepository
import ma.beestor.admin.core.Roles
import ma.beestor.admin.core.Section
import ma.beestor.admin.model.Advanced
import ma.beestor.admin.model.Coupon
import ma.beestor.admin.model.Message
import ma.beestor.admin.model.Order
import ma.beestor.admin.model.Product
import ma.beestor.admin.model.Role
import ma.beestor.admin.model.StaffMember
import ma.beestor.admin.model.StoreSettings
import ma.beestor.admin.model.Subscriber
import ma.beestor.admin.update.UpdateManager
import ma.beestor.admin.update.UpdateState

data class DashboardState(
    val user: FirebaseUser? = null,
    val role: Role = Role.NONE,
    val staff: Map<String, StaffMember> = emptyMap(),
    val products: List<Product> = emptyList(),
    val orders: List<Order> = emptyList(),
    val messages: List<Message> = emptyList(),
    val subscribers: List<Subscriber> = emptyList(),
    val coupons: List<Coupon> = emptyList(),
    val settings: StoreSettings = StoreSettings(),
    val advanced: Advanced = Advanced(),
    val syncing: Boolean = true,
    val loginError: String? = null,
    val busy: Boolean = false,
    val update: UpdateState = UpdateState(),
) {
    val signedIn: Boolean get() = user != null
    val sections: List<Section> get() = Roles.sectionsFor(role)
    val unreadMessages: Int get() = messages.count { !it.read }
    val lowStock: List<Product> get() = products.filter { !it.hidden && it.stock <= advanced.lowStock }
    val revenue: Double get() = orders.filter { it.status != "cancelled" }.sumOf { it.total }
    val newOrders: Int get() = orders.count { it.status == "new" }
    val userName: String
        get() {
            val uid = user?.uid
            val rec = if (uid != null) staff[uid] else null
            return rec?.name?.takeIf { it.isNotBlank() }
                ?: user?.email?.substringBefore("@")
                ?: ""
        }
}

/**
 * Single source of truth for the dashboard: it owns auth, the live RTDB bridge
 * and the update state, and the whole UI reads from [state].
 */
class MainViewModel(app: Application) : AndroidViewModel(app), RealtimeRepository.Listener {

    private val auth = AuthRepository()
    private val repo = RealtimeRepository()
    private val updates = UpdateManager(app)

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { fa ->
        val u = fa.currentUser
        val wasSignedIn = _state.value.user != null
        _state.update { it.copy(user = u, role = Roles.roleOf(u, it.staff)) }
        when {
            u != null && !wasSignedIn -> {
                // First sign-in: attach RTDB listeners now that the rules allow it.
                repo.bind(this)
                checkForUpdates()
            }
            u == null -> {
                repo.unbind()
                _state.update {
                    it.copy(
                        staff = emptyMap(), products = emptyList(), orders = emptyList(),
                        messages = emptyList(), subscribers = emptyList(), coupons = emptyList(),
                        settings = StoreSettings(), advanced = Advanced(), syncing = true,
                        role = Role.NONE,
                    )
                }
            }
        }
    }

    init {
        FirebaseInit.ensure(app)
    }

    fun start() {
        auth.addStateListener(authListener)
    }

    fun stop() {
        auth.removeStateListener(authListener)
    }

    // ---- auth ----

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(loginError = "أدخل البريد وكلمة المرور") }
            return
        }
        _state.update { it.copy(busy = true, loginError = null) }
        auth.signIn(email, password)
            .addOnCompleteListener { task ->
                _state.update {
                    it.copy(busy = false, loginError = if (task.isSuccessful) null else auth.errorMessage(task.exception))
                }
            }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _state.update { it.copy(loginError = "أدخل بريدك الإلكتروني أولاً") }
            return
        }
        auth.sendPasswordReset(email)
        _state.update { it.copy(loginError = "إن كان البريد مرتبطًا بحساب فسيصلك رابط إعادة التعيين") }
    }

    fun signOut() = auth.signOut()

    fun clearLoginError() = _state.update { it.copy(loginError = null) }

    // ---- live data (RealtimeRepository.Listener) ----

    override fun onStaff(map: Map<String, StaffMember>) = _state.update {
        it.copy(staff = map, role = Roles.roleOf(it.user, map), syncing = false)
    }

    override fun onProducts(list: List<Product>) = _state.update { it.copy(products = list) }

    override fun onOrders(list: List<Order>) = _state.update { it.copy(orders = list) }

    override fun onMessages(list: List<Message>) = _state.update { it.copy(messages = list) }

    override fun onSubscribers(list: List<Subscriber>) = _state.update { it.copy(subscribers = list) }

    override fun onCoupons(list: List<Coupon>) = _state.update { it.copy(coupons = list) }

    override fun onSettings(value: StoreSettings) = _state.update { it.copy(settings = value) }

    override fun onAdvanced(value: Advanced) = _state.update {
        val forced = value.minAppVersionCode > BuildConfig.VERSION_CODE
        val info = it.update.info?.let { u -> u.copy(mandatory = u.mandatory || forced) }
        it.copy(advanced = value, update = it.update.copy(info = info))
    }

    // ---- writes ----

    fun setOrderStatus(code: String, status: String) = repo.setOrderStatus(code, status)

    fun toggleProductHidden(p: Product) = repo.setProductHidden(p.id, !p.hidden)

    fun setProductStock(p: Product, stock: Int) = repo.setProductStock(p.id, stock.coerceAtLeast(0))

    fun setProductPrice(p: Product, price: Double) = repo.setProductPrice(p.id, price.coerceAtLeast(0.0))

    fun markMessageRead(m: Message) = repo.markMessageRead(m.id, !m.read)

    fun deleteMessage(m: Message) = repo.deleteMessage(m.id)

    fun saveStaff(uid: String, member: StaffMember) = repo.saveStaff(uid, member)

    fun deleteStaff(uid: String) = repo.deleteStaff(uid)

    fun saveSettings(s: StoreSettings) = repo.saveSettings(s)

    fun saveAdvanced(a: Advanced) = repo.saveAdvanced(a)

    // ---- updates ----

    fun checkForUpdates() {
        _state.update { it.copy(update = it.update.copy(checking = true, error = null)) }
        viewModelScope.launch {
            val info = updates.fetch()
            val forced = _state.value.advanced.minAppVersionCode > BuildConfig.VERSION_CODE
            _state.update { st ->
                st.copy(
                    update = st.update.copy(
                        checking = false,
                        info = info?.copy(mandatory = info.mandatory || forced),
                    )
                )
            }
        }
    }

    fun startUpdate() {
        val info = _state.value.update.info ?: return
        if (!info.hasUrl) {
            _state.update { it.copy(update = it.update.copy(error = "رابط التحديث غير متوفّر")) }
            return
        }
        if (!updates.canInstall()) {
            _state.update {
                it.copy(update = it.update.copy(awaitingInstall = true, error = "اسمح بتثبيت التطبيقات من هذا المصدر ثم أعد المحاولة"))
            }
            updates.openInstallSettings()
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(update = it.update.copy(progress = 0, error = null)) }
            runCatching { updates.download(info) { p -> _state.update { it.copy(update = it.update.copy(progress = p)) } } }
                .onSuccess { apk ->
                    _state.update { it.copy(update = it.update.copy(ready = true)) }
                    runCatching { updates.install(apk) }
                        .onFailure { e -> _state.update { it.copy(update = it.update.copy(error = e.message ?: "تعذّر تشغيل المثبّت")) } }
                }
                .onFailure { e ->
                    _state.update { it.copy(update = it.update.copy(progress = -1, error = e.message ?: "تعذّر التنزيل")) }
                }
        }
    }

    fun dismissUpdate() {
        if (_state.value.update.forced) return
        _state.update { it.copy(update = it.update.copy(dismissed = true)) }
    }

    fun installPermissionChanged() {
        // Called when returning from the unknown-sources settings screen: retry
        // only if we were actually blocked on that permission.
        val st = _state.value.update
        if (st.awaitingInstall && st.info != null && updates.canInstall()) {
            _state.update { it.copy(update = it.update.copy(awaitingInstall = false, error = null)) }
            startUpdate()
        }
    }

    override fun onCleared() {
        stop()
        repo.unbind()
        super.onCleared()
    }
}
