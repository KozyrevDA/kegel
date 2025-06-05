/*
 * Copyright 2021 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.permissions

import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

internal class ResolverFragment : Fragment() {

    init {
        retainInstance = true
    }

    private var permissionCallback: PermissionCallback? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissionResults ->
            val permissionCallback = permissionCallback ?: return@registerForActivityResult
            this.permissionCallback = null

            val isCancelled = permissionResults.isEmpty()
            if (isCancelled) {
                permissionCallback.callback.invoke(
                    Result.success(CanceledResponse(permissionCallback.permission))
                )
                return@registerForActivityResult
            }

            val success = permissionResults.values.all { it }
            if (success) {
                permissionCallback.callback.invoke(Result.success(GrantedResponse(permissionCallback.permission)))
            } else {
                if (shouldShowRequestPermissionRationale(permissionResults.keys.first())) {
                    permissionCallback.callback.invoke(
                        Result.success(DeniedResponse(permissionCallback.permission))
                    )
                } else {
                    permissionCallback.callback.invoke(
                        Result.success(DeniedAlwaysResponse(permissionCallback.permission))
                    )
                }
            }
        }

    fun requestPermission(
        permission: Permission,
        permissions: List<String>,
        callback: (Result<PermissionResponse>) -> Unit
    ) {
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.CREATED) {
                val toRequest = permissions.filter {
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        it
                    ) != PackageManager.PERMISSION_GRANTED
                }

                if (toRequest.isEmpty()) {
                    callback.invoke(Result.success(GrantedResponse(permission)))
                    return@repeatOnLifecycle
                }

                permissionCallback?.let {
                    it.callback.invoke(Result.success(CanceledResponse(it.permission)))
                    permissionCallback = null
                }

                permissionCallback = PermissionCallback(permission, callback)

                requestPermissionLauncher.launch(toRequest.toTypedArray())
            }
        }
    }

    private class PermissionCallback(
        val permission: Permission,
        val callback: (Result<PermissionResponse>) -> Unit
    )
}