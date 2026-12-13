package id.jamalarjuna.pengeluaranku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import id.jamalarjuna.pengeluaranku.ui.home.HomeScreen
import id.jamalarjuna.pengeluaranku.ui.home.HomeViewModel
import id.jamalarjuna.pengeluaranku.ui.home.TransactionFormScreen
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        setContent {
            PengeluarankuTheme {
                val uiState by viewModel.uiState.collectAsState()
                val form = uiState.form
                if (form != null) {
                    TransactionFormScreen(
                        form = form,
                        onAmountChanged = viewModel::onAmountInputChanged,
                        onTypeSelected = viewModel::onTypeSelected,
                        onCategorySelected = viewModel::onCategorySelected,
                        onMerchantChanged = viewModel::onMerchantChanged,
                        onDateSelected = viewModel::onDateSelected,
                        onSaveClick = viewModel::saveTransaction,
                        onDeleteClick = viewModel::requestDeleteConfirmation,
                        onConfirmDelete = viewModel::confirmDeleteTransaction,
                        onDismissDelete = viewModel::dismissDeleteConfirmation,
                        onDismiss = viewModel::dismissForm,
                    )
                } else {
                    HomeScreen(
                        uiState = uiState,
                        onPreviousMonth = viewModel::selectPreviousMonth,
                        onNextMonth = viewModel::selectNextMonth,
                        onAddClick = viewModel::openAddForm,
                        onTransactionClick = viewModel::openEditForm,
                        onRetry = viewModel::retry,
                    )
                }
            }
        }
    }
}
