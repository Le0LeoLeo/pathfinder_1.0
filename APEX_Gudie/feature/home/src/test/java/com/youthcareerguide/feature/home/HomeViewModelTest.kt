package com.youthcareerguide.feature.home

import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

/**
 * HomeViewModel 單元測試
 * 展示如何測試 ViewModel 的業務邏輯
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    
    private lateinit var viewModel: HomeViewModel
    private lateinit var mockUserRepository: UserRepository
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockUserRepository = mockk()
        viewModel = HomeViewModel(mockUserRepository)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `當載入用戶資料成功時，應該更新用戶狀態`() = runTest {
        // Given
        val mockUser = User(
            id = "1",
            name = "測試用戶",
            email = "test@example.com"
        )
        coEvery { mockUserRepository.getUserById("1") } returns Result.Success(mockUser)
        
        // When
        viewModel.refresh()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val user = viewModel.user.value
        assertEquals(mockUser, user)
        
        val uiState = viewModel.uiState.value
        assertFalse(uiState.isLoading)
        assertNull(uiState.error)
    }
    
    @Test
    fun `當載入用戶資料失敗時，應該顯示錯誤訊息`() = runTest {
        // Given
        val errorMessage = "網路錯誤"
        coEvery { mockUserRepository.getUserById("1") } returns Result.Error(Exception(errorMessage))
        
        // When
        viewModel.refresh()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertFalse(uiState.isLoading)
        assertEquals(errorMessage, uiState.error)
    }
    
    @Test
    fun `當清除錯誤時，應該移除錯誤訊息`() = runTest {
        // Given
        val errorMessage = "網路錯誤"
        coEvery { mockUserRepository.getUserById("1") } returns Result.Error(Exception(errorMessage))
        viewModel.refresh()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.clearError()
        
        // Then
        val uiState = viewModel.uiState.value
        assertNull(uiState.error)
    }
    
    @Test
    fun `初始狀態應該是載入中`() {
        // Given & When
        val uiState = viewModel.uiState.value
        
        // Then
        assertTrue(uiState.isLoading)
        assertNull(uiState.error)
    }
}
