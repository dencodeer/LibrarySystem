interface BookActions {
    fun takeBook(book: Book)
    fun returnBook(book: Book)
}

interface AdminActions {
    fun addBook(book: Book)
    fun removeBook(book: Book)
}

data class Book(val id: Int, val title: String, val author: String)

class BookCatalog {
    private val books = mutableListOf<Book>()

    fun getAllBooks(): List<Book> = books.toList()
    fun addBook(book: Book) = books.add(book)
    fun removeBook(book: Book) = books.remove(book)
    fun findBookById(id: Int): Book? = books.find { it.id == id }
}

class Reader(private val catalog: BookCatalog) : BookActions {
    private val borrowedBooks = mutableListOf<Book>()

    override fun takeBook(book: Book) {
        val availableBook = catalog.findBookById(book.id)
        if (availableBook != null) {
            borrowedBooks.add(availableBook)
            catalog.removeBook(availableBook)
            println("Читатель взял книгу: ${book.title}")
        } else {
            println("Книга '${book.title}' недоступна")
        }
    }

    override fun returnBook(book: Book) {
        if (borrowedBooks.remove(book)) {
            catalog.addBook(book)
            println("Читатель вернул книгу: ${book.title}")
        }
    }

    fun getBorrowedBooks(): List<Book> = borrowedBooks.toList()
}

class Administrator(private val catalog: BookCatalog) : AdminActions {
    override fun addBook(book: Book) {
        catalog.addBook(book)
        println("Администратор добавил книгу: ${book.title}")
    }

    override fun removeBook(book: Book) {
        if (catalog.removeBook(book)) {
            println("Администратор удалил книгу: ${book.title}")
        }
    }

    fun viewAllBooks() {
        println("Все книги в каталоге")
        catalog.getAllBooks().forEach {
            println("- ${it.title} (${it.author})")
        }
    }
}

class User(
    private val name: String,
    catalog: BookCatalog
) : BookActions by Reader(catalog), AdminActions by Administrator(catalog) {

    fun getUserInfo() = "Пользователь: $name"
}

fun main() {
    println("Система библиотека\n")

    val catalog = BookCatalog()

    val user = User("Иван Иван", catalog)
    println(user.getUserInfo())

    user.addBook(Book(1, "Преступление и наказание", "Ф. Достоевский"))
    user.addBook(Book(2, "Мастер и Маргарита", "М. Булгаков"))
    user.addBook(Book(3, "1984", "Дж. Оруэлл"))

    val admin = Administrator(catalog)
    admin.viewAllBooks()

    println("\nФункции читателя")

    val crimeBook = Book(1, "Преступление и наказание", "Ф. Достоевский")
    user.takeBook(crimeBook)

    user.takeBook(crimeBook)

    user.returnBook(crimeBook)

    println("\n--- Финальное состояние каталога ---")
    admin.viewAllBooks()
}