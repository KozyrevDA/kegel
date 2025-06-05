package dev.icerock.moko.permissions

abstract class PermissionResponse(
    val permission: Permission,
    message: String? = null
)

class GrantedResponse(
    permission: Permission,
    message: String? = null
) : PermissionResponse(permission, message)

class DeniedResponse(
    permission: Permission,
    message: String? = null
) : PermissionResponse(permission, message)

class DeniedAlwaysResponse(
    permission: Permission,
    message: String? = null
) : PermissionResponse(permission, message)

class CanceledResponse(
    permission: Permission,
    message: String? = null
) : PermissionResponse(permission, message)