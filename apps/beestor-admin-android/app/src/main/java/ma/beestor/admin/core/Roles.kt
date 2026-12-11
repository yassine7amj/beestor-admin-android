package ma.beestor.admin.core

import com.google.firebase.auth.FirebaseUser
import ma.beestor.admin.model.Role
import ma.beestor.admin.model.StaffMember

/** Sections shown in the dashboard navigation. */
enum class Section(val label: String) {
    OVERVIEW("النظرة العامة"),
    ORDERS("الطلبات"),
    PRODUCTS("المنتجات"),
    MESSAGES("الرسائل"),
    STAFF("الفريق والصلاحيات"),
    SETTINGS("الإعدادات"),
    ADVANCED("إعدادات متقدّمة"),
}

/**
 * Resolves the access level of a signed-in user from the staff registry
 * (staff/main in RTDB). Mirrors roleOf() in bs-store.js so the app and the
 * website always agree on who may see what.
 */
object Roles {

    fun isMainOwner(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.uid == AppConfig.OWNER_UID ||
            (!user.email.isNullOrEmpty() && user.email == AppConfig.OWNER_EMAIL)
    }

    fun roleOf(user: FirebaseUser?, staff: Map<String, StaffMember>): Role {
        if (user == null) return Role.NONE
        if (isMainOwner(user)) return Role.OWNER
        val rec = staff[user.uid]
        if (rec != null) {
            if (!rec.on) return Role.NONE
            if (rec.role.isNotBlank()) {
                return when (rec.role) {
                    "owner" -> Role.OWNER
                    "manager" -> Role.MANAGER
                    // Any other non-empty role falls back to the base staff level,
                    // exactly like canSee() on the website.
                    else -> Role.STAFF
                }
            }
        }
        // Fallback: the legacy hard-coded staff list grants base "staff" access.
        if (AppConfig.LEGACY_STAFF.contains(user.uid)) return Role.STAFF
        return Role.NONE
    }

    fun isStaff(user: FirebaseUser?, staff: Map<String, StaffMember>): Boolean =
        roleOf(user, staff) != Role.NONE

    /** Owner: everything. Manager: everything but staff/advanced settings. Staff: read-only floors. */
    fun canSee(role: Role, section: Section): Boolean = when (role) {
        Role.OWNER -> true
        Role.MANAGER -> section != Section.STAFF && section != Section.ADVANCED
        Role.STAFF -> section == Section.OVERVIEW ||
            section == Section.ORDERS ||
            section == Section.MESSAGES
        Role.NONE -> false
    }

    fun sectionsFor(role: Role): List<Section> = Section.entries.filter { canSee(role, it) }
}
