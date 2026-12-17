package id.jamalarjuna.pengeluaranku.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R

@Composable
fun NotificationPermissionInfoScreen(
    onOpenNotificationSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = "Akses notifikasi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp)
                        .semantics { heading() },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Text(
                    text = "Catatin membaca notifikasi dari aplikasi yang kamu pilih untuk mencatat transaksi. Datanya disimpan di HP ini dan tidak dikirim ke mana pun.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(20.dp))
                PermissionInfoSection(
                    title = "Yang dibaca",
                    body = "Judul dan isi notifikasi hanya dari aplikasi yang kamu centang di Pengaturan. Notifikasi dari aplikasi lain dilewati tanpa dibaca.",
                )

                Spacer(modifier = Modifier.height(16.dp))
                PermissionInfoSection(
                    title = "Yang disimpan",
                    body = "Nominal, jenis transaksi, waktu, nama aplikasi sumber, dan teks asli selama status Perlu dicek. Teks asli dihapus setelah dikonfirmasi atau dibuang.",
                )

                Spacer(modifier = Modifier.height(16.dp))
                PermissionInfoSection(
                    title = "Privasi",
                    body = "Aplikasi ini tidak memiliki izin internet. Semua data disimpan di HP ini dan tidak dicadangkan ke cloud.",
                )

                Spacer(modifier = Modifier.height(16.dp))
                PermissionInfoSection(
                    title = "Jika izin terkunci di Android 13+",
                    body = "Untuk pemasangan di luar Play Store, buka Info aplikasi, ketuk menu titik tiga di kanan atas, pilih Izinkan setelan terbatas, lalu kembali ke Akses Notifikasi.",
                )

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onOpenNotificationSettings,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = "Buka Akses Notifikasi")
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenAppInfo,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = "Buka Info Aplikasi")
                }
            }
        }
    }
}

@Composable
private fun PermissionInfoSection(
    title: String,
    body: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
