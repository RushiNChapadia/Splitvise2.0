package com.code4galaxy.splitvise.data.repository

import javax.inject.Inject

class SaveUserTokenUseCase @Inject constructor(
    private val userRepository: FirestoreUserRepository
) {
    suspend operator fun invoke(userId: String, token: String) {
        userRepository.saveUserToken(userId, token)

    }
}
