package minnseong.library.dto.book.request

import minnseong.library.domain.book.BookType

data class BookRequest (
    val name: String,
    val type: BookType,
)
