package minnseong.library.domain.user

interface UserRepositoryCustom {

    fun findAllWithHistories(): List<User>
}