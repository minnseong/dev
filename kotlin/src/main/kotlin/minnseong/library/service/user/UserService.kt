package minnseong.library.service.user

import minnseong.library.domain.user.User
import minnseong.library.domain.user.UserRepository
import minnseong.library.domain.user.loanhistory.UserLoanStatus
import minnseong.library.dto.user.request.UserCreateRequest
import minnseong.library.dto.user.request.UserUpdateRequest
import minnseong.library.dto.user.response.UserLoanHistoryResponse
import minnseong.library.dto.user.response.BookHistoryResponse
import minnseong.library.dto.user.response.UserResponse
import minnseong.library.util.findByIdOrThrow
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService constructor(
    private val userRepository: UserRepository,
) {

    @Transactional
    fun saveUser(request: UserCreateRequest) {
        val user = User(request.name, request.age)
        userRepository.save(user)
    }

    @Transactional(readOnly = true)
    fun getUsers() : List<UserResponse> {
        return userRepository.findAll()
            .map { user -> UserResponse.of(user) }
//            .map { UserResponse(it) }
    }

    @Transactional
    fun updateUserName(request: UserUpdateRequest) {
        val user = userRepository.findByIdOrThrow(request.id)
        user.updateName(request.name)
    }

    @Transactional
    fun deleteUser(name : String) {
        val user = userRepository.findByName(name) ?: throw IllegalArgumentException()
        userRepository.delete(user)
    }

    @Transactional(readOnly = true)
    fun getUserLoanHistories(): List<UserLoanHistoryResponse> {
        return userRepository.findAllWithHistories()
            .map(UserLoanHistoryResponse::of)
    }
}