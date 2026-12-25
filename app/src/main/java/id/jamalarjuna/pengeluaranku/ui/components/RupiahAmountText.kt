package id.jamalarjuna.pengeluaranku.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

enum class RupiahSignMode {
    Plain,
    Signed,
    ExpenseNegative,
    IncomePositive,
}

private val INDONESIAN_LOCALE: Locale = Locale.forLanguageTag("id-ID")
private val INTEGER_FORMATTER: ThreadLocal<NumberFormat> = ThreadLocal.withInitial {
    NumberFormat.getIntegerInstance(INDONESIAN_LOCALE).apply {
        maximumFractionDigits = 0
    }
}

fun formatDisplayRupiah(
    amount: Long,
    signMode: RupiahSignMode = RupiahSignMode.Plain,
): String {
    val formatter = INTEGER_FORMATTER.get()
        ?: NumberFormat.getIntegerInstance(INDONESIAN_LOCALE).apply { maximumFractionDigits = 0 }
    val formattedNumber = formatter.format(abs(amount))
    val prefix = when (signMode) {
        RupiahSignMode.Plain -> if (amount < 0L) "-Rp " else "Rp "
        RupiahSignMode.Signed -> when {
            amount > 0L -> "+Rp "
            amount < 0L -> "-Rp "
            else -> "Rp "
        }
        RupiahSignMode.ExpenseNegative -> if (amount == 0L) "Rp " else "-Rp "
        RupiahSignMode.IncomePositive -> if (amount == 0L) "Rp " else "+Rp "
    }
    return "$prefix$formattedNumber"
}

@Composable
fun RupiahAmountText(
    amount: Long,
    modifier: Modifier = Modifier,
    signMode: RupiahSignMode = RupiahSignMode.Plain,
    style: TextStyle = AppTheme.type.bodyLarge,
    color: Color = AppTheme.colors.textPrimary,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
) {
    val formattedText = remember(amount, signMode) {
        formatDisplayRupiah(amount = amount, signMode = signMode)
    }
    Text(
        text = formattedText,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}
