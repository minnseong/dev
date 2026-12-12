package minnseong.library.repository.book

import minnseong.library.domain.book.QBook.book
import minnseong.library.dto.book.response.BookStatResponse
import com.querydsl.core.types.Projections
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.stereotype.Component

@Component
class BookQueryDslRepository(
    private val queryFactory: JPAQueryFactory,
) {

    fun getStats(): List<BookStatResponse> {
        return queryFactory.select(Projections.constructor(
            BookStatResponse::class.java,
            book.type,
            book.id.count())
        )
            .from(book)
            .groupBy(book.type)
            .fetch()
    }
}