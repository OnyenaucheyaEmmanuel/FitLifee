package com.emmanuel.fitlife.util

/**
 * Very simple in-memory session holder for the currently logged-in user.
 * For a real app you'd use DataStore / auth backend; for this prototype this is enough.
 */
object SessionManager {
    var currentUserEmail: String? = null
}
