package inyo.pam.satuoktober.data.repository

import inyo.pam.satuoktober.data.local.FavoriteStudentDao
import inyo.pam.satuoktober.data.local.FavoriteStudentEntity
import inyo.pam.satuoktober.data.model.Student
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(
    private val dao: FavoriteStudentDao
) {
    fun observeIsFavorite(id: Int): Flow<Boolean> =
        dao.observeIsFavorite(id)
    fun observeFavorites(): Flow<List<FavoriteStudentEntity>> =
        dao.observeFavorites()
    suspend fun add(student: Student) {
        dao.insert(
            FavoriteStudentEntity(
                id = student.id,
                firstName = student.name,
                lastName = "",
                email = student.email

            )
        )
    }
    suspend fun remove(id: Int) {
        dao.deleteById(id)
    }
}