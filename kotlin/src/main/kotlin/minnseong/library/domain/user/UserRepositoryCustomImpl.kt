package minnseong.library.domain.user

import minnseong.library.domain.user.QUser.user
import minnseong.library.domain.user.loanhistory.QUserLoanHistory.userLoanHistory
import com.querydsl.jpa.impl.JPAQueryFactory

class UserRepositoryCustomImpl(
    private val queryFactory: JPAQueryFactory
) : UserRepositoryCustom {

    override fun findAllWithHistories(): List<User> {
        return queryFactory.select(user).distinct()
            .from(user)
            .leftJoin(userLoanHistory).on(user.id.eq(userLoanHistory.id)).fetchJoin()
            .fetch()
    }
}