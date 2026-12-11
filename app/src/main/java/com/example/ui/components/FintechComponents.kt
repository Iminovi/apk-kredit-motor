package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.entity.StatusPengajuan
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnNavyContainer
import com.example.ui.theme.OnRoseContainer
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KreditTopBar(
  title: String,
  onBack: (() -> Unit)? = null,
  actions: @Composable () -> Unit = {},
) {
  CenterAlignedTopAppBar(
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    navigationIcon = {
      if (onBack != null) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("top_bar_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Kembali",
          )
        }
      }
    },
    actions = { actions() },
    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
      containerColor = MaterialTheme.colorScheme.background,
      titleContentColor = MaterialTheme.colorScheme.onBackground,
    ),
  )
}

@Composable
fun SearchInputBar(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  testTag: String = "search_input",
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = modifier
      .fillMaxWidth()
      .testTag(testTag),
    placeholder = { Text(placeholder) },
    leadingIcon = {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(onClick = { onQueryChange("") }) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Hapus pencarian",
          )
        }
      }
    },
    singleLine = true,
    shape = RoundedCornerShape(14.dp),
  )
}

@Composable
fun FintechCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  content: @Composable () -> Unit,
) {
  val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
  if (onClick != null) {
    Card(
      onClick = onClick,
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = containerColor),
      border = border,
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      content()
    }
  } else {
    Card(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = containerColor),
      border = border,
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      content()
    }
  }
}

@Composable
fun StatusBadge(status: StatusPengajuan, modifier: Modifier = Modifier) {
  val (bg, fg) = when (status) {
    StatusPengajuan.MENUNGGU -> AmberContainer to OnAmberContainer
    StatusPengajuan.DISETUJUI -> NavyContainer to OnNavyContainer
    StatusPengajuan.DITOLAK -> RoseContainer to OnRoseContainer
    StatusPengajuan.LUNAS -> EmeraldContainer to OnEmeraldContainer
  }
  val dotColor = when (status) {
    StatusPengajuan.MENUNGGU -> AmberPending
    StatusPengajuan.DISETUJUI -> NavyPrimary
    StatusPengajuan.DITOLAK -> RoseDanger
    StatusPengajuan.LUNAS -> EmeraldSuccess
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = bg,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        modifier = Modifier.size(7.dp),
        shape = CircleShape,
        color = dotColor,
        content = {},
      )
      Text(
        text = status.label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = fg,
      )
    }
  }
}

@Composable
fun MonoNominalText(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.onSurface,
  fontWeight: FontWeight = FontWeight.Bold,
  style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
) {
  Text(
    text = text,
    modifier = modifier,
    style = style.copy(
      fontFamily = JetBrainsMonoFamily,
      fontWeight = fontWeight,
    ),
    color = color,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
fun EmptyDataState(
  icon: ImageVector,
  title: String,
  description: String,
  primaryActionLabel: String,
  onPrimaryAction: () -> Unit,
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 28.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      modifier = Modifier.size(72.dp),
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(34.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = description,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    Button(
      onClick = onPrimaryAction,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
      ),
      modifier = Modifier.testTag("empty_primary_action"),
    ) {
      Text(primaryActionLabel)
    }
    if (secondaryActionLabel != null && onSecondaryAction != null) {
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedButton(
        onClick = onSecondaryAction,
        modifier = Modifier.testTag("empty_secondary_action"),
      ) {
        Text(secondaryActionLabel)
      }
    }
  }
}

@Composable
fun ConfirmDeleteDialog(
  title: String,
  message: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
        modifier = Modifier.testTag("confirm_delete_button"),
      ) {
        Text("Hapus")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal")
      }
    },
  )
}

@Composable
fun NumericOutlinedField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  prefixText: String? = "Rp",
  suffixText: String? = null,
  isDecimal: Boolean = false,
  supportingText: String? = null,
  isError: Boolean = false,
  testTag: String = "",
) {
  OutlinedTextField(
    value = value,
    onValueChange = { raw ->
      val filtered = if (isDecimal) {
        raw.filter { it.isDigit() || it == '.' || it == ',' }
      } else {
        raw.filter { it.isDigit() }
      }
      onValueChange(filtered)
    },
    label = { Text(label) },
    prefix = prefixText?.let { { Text(it) } },
    suffix = suffixText?.let { { Text(it) } },
    supportingText = supportingText?.let { { Text(it) } },
    isError = isError,
    singleLine = true,
    keyboardOptions = KeyboardOptions(
      keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
    ),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier
      .fillMaxWidth()
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  )
}

@Composable
fun DetailInfoRow(
  label: String,
  value: String,
  isMonospace: Boolean = false,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
    Spacer(modifier = Modifier.width(12.dp))
    if (isMonospace) {
      MonoNominalText(
        text = value,
        color = valueColor,
        style = MaterialTheme.typography.bodyLarge,
      )
    } else {
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = valueColor,
      )
    }
  }
}
