package minnseong.library.dto.book.response

import minnseong.library.domain.book.BookType

data class BookStatResponse(
    val type: BookType,
    val count: Long,
)
