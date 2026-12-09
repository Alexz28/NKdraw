package com.mwprod.nkdraw.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mwprod.nkdraw.R

/**
 * Logotipo MW (el logo.png original, sin modificar).
 *
 * El glifo del logotipo ya forma las letras "M" y "W", por lo que el texto "MW" no se repite
 * al lado por defecto. Si se prefiere mostrarlo igualmente, basta con `showWordmark = true`.
 */
@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    showWordmark: Boolean = false,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = stringResource(R.string.logo_description),
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.24f)),
        )
        if (showWordmark) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.brand_mw),
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        }
    }
}
