package minnseong.library.service.book

import minnseong.library.domain.book.Book
import minnseong.library.domain.book.BookRepository
import minnseong.library.domain.user.UserRepository
import minnseong.library.domain.user.loanhistory.UserLoanStatus
import minnseong.library.dto.book.request.BookLoanRequest
import minnseong.library.dto.book.request.BookRequest
import minnseong.library.dto.book.request.BookReturnRequest
import minnseong.library.dto.book.response.BookStatResponse
import minnseong.library.repository.book.BookQueryDslRepository
import minnseong.library.repository.user.loanhistory.UserLoanHistoryQuerydslRepository
import minnseong.library.util.fail
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BookService constructor(
    private val bookRepository: BookRepository,
    private val bookQueryDslRepository: BookQueryDslRepository,
    private val userRepository: UserRepository,
    private val userLoanHistoryQuerydslRepository: UserLoanHistoryQuerydslRepository,
){

    @Transactional
    fun saveBook(request: BookRequest) {
        val newBook = Book(request.name, request.type)
        bookRepository.save(newBook)
    }

    @Transactional
    fun loanBook(request: BookLoanRequest) {
        val book = bookRepository.findByName(request.bookName) ?: fail()

        if (userLoanHistoryQuerydslRepository.find(request.bookName, UserLoanStatus.LOANED) != null) {
            throw IllegalArgumentException("진작 대출되어 있는 책입니다");
        }

        val user = userRepository.findByName(request.userName) ?: fail()
        user.loanBook(book)
    }

    @Transactional
    fun returnBook(request: BookReturnRequest) {
        val user = userRepository.findByName(request.userName) ?: fail()
        user.returnBook(request.bookName)
    }

    @Transactional(readOnly = true)
    fun countLoanedBook(): Int {
        return userLoanHistoryQuerydslRepository.count(UserLoanStatus.LOANED).toInt()
    }

    fun getBookStatistics(): List<BookStatResponse> {

        return bookQueryDslRepository.getStats()
    }
}