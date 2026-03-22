package com.example.chargelinkapp.data.repository

import com.example.chargelinkapp.data.api.UserApiService
import com.example.chargelinkapp.data.model.ApiResponse
import com.example.chargelinkapp.data.model.UserDto
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userApiService: UserApiService
) {

    /**
     * 根据手机号获取用户信息
     */
    suspend fun getUserByPhone(phoneNumber: String): Result<UserDto> {
        return try {
            val response = userApiService.getUserByPhone(phoneNumber)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.data!!)
                } else {
                    Result.failure(Exception(apiResponse.message ?: "获取用户信息失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 根据用户ID获取用户信息
     */
    suspend fun getUserById(userId: Long): Result<UserDto> {
        return try {
            val response = userApiService.getUserById(userId)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.data!!)
                } else {
                    Result.failure(Exception(apiResponse.message ?: "获取用户信息失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 更新用户昵称
     */
    suspend fun updateNickname(userId: Long, nickname: String): Result<String> {
        return try {
            val response = userApiService.updateNickname(userId, nickname)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.message ?: "昵称更新成功")
                } else {
                    Result.failure(Exception(apiResponse.message ?: "昵称更新失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 更新用户邮箱
     */
    suspend fun updateEmail(userId: Long, email: String): Result<String> {
        return try {
            val response = userApiService.updateEmail(userId, email)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.message ?: "邮箱更新成功")
                } else {
                    Result.failure(Exception(apiResponse.message ?: "邮箱更新失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 更新用户头像
     */
    suspend fun updateAvatar(userId: Long, avatarUrl: String): Result<String> {
        return try {
            val response = userApiService.updateAvatar(userId, avatarUrl)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.message ?: "头像更新成功")
                } else {
                    Result.failure(Exception(apiResponse.message ?: "头像更新失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 批量更新用户信息
     */
    suspend fun updateUserProfile(
        userId: Long,
        nickname: String? = null,
        email: String? = null,
        avatarUrl: String? = null
    ): Result<String> {
        return try {
            val response = userApiService.updateUserProfile(userId, nickname, email, avatarUrl)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.message ?: "用户信息更新成功")
                } else {
                    Result.failure(Exception(apiResponse.message ?: "用户信息更新失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 用户登录
     */
    suspend fun login(phoneNumber: String, password: String): Result<Boolean> {
        return try {
            val response = userApiService.login(phoneNumber, password)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.data ?: false)
                } else {
                    Result.failure(Exception(apiResponse.message ?: "登录失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 用户注册
     */
    suspend fun register(phoneNumber: String, password: String, nickname: String?): Result<Boolean> {
        return try {
            val response = userApiService.register(phoneNumber, password, nickname)
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.isSuccess) {
                    Result.success(apiResponse.data ?: false)
                } else {
                    Result.failure(Exception(apiResponse.message ?: "注册失败"))
                }
            } else {
                Result.failure(Exception("网络请求失败: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 上传用户头像
     * @param userId 用户ID
     * @param imageFile 头像图片文件
     * @return 上传成功后的头像URL
     */
    suspend fun uploadAvatar(userId: Long, imageFile: File): Result<String> {
        return try {
            // Step 1: 上传文件到服务器
            val requestBody = imageFile.asRequestBody("image/*".toMediaType())
            val filePart = MultipartBody.Part.createFormData("file", imageFile.name, requestBody)
            val folderPart = "avatars".toRequestBody("text/plain".toMediaType())
            
            val uploadResponse = userApiService.uploadFile(folderPart, filePart)
            if (!uploadResponse.isSuccessful || uploadResponse.body() == null) {
                return Result.failure(Exception("文件上传失败: ${uploadResponse.code()} ${uploadResponse.message()}"))
            }
            
            val uploadApiResponse = uploadResponse.body()!!
            if (!uploadApiResponse.isSuccess || uploadApiResponse.data == null) {
                return Result.failure(Exception(uploadApiResponse.message ?: "文件上传失败"))
            }
            
            val avatarUrl = uploadApiResponse.data!!["url"]
            if (avatarUrl.isNullOrEmpty()) {
                return Result.failure(Exception("获取头像URL失败"))
            }
            
            // Step 2: 更新用户头像URL
            val updateResponse = userApiService.updateAvatar(userId, avatarUrl)
            if (updateResponse.isSuccessful && updateResponse.body() != null) {
                val updateApiResponse = updateResponse.body()!!
                if (updateApiResponse.isSuccess) {
                    Result.success(avatarUrl)
                } else {
                    Result.failure(Exception(updateApiResponse.message ?: "更新头像失败"))
                }
            } else {
                Result.failure(Exception("更新头像失败: ${updateResponse.code()} ${updateResponse.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}