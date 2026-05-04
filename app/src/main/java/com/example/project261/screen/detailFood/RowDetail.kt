package com.example.project261.screen.detailFood

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project261.R
import com.example.project261.domain.FoodModel

@Composable
fun RowDetail(item: FoodModel, modifier: Modifier = Modifier){
    Row(
        modifier = Modifier
            .padding(16.dp)
            .height(54.dp)
            .background(color = colorResource(R.color.black3),
                RoundedCornerShape(50.dp)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.time_color),
            contentDescription = null
        )

        Text(
            "${item.timeValue}min",
            modifier = Modifier.padding(start = 8.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.width(48.dp))
        Image(painter = painterResource(R.drawable.star),
            contentDescription = null)
        Text(
            "${item.star}min",
            modifier = Modifier.padding(start = 8.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.width(48.dp))
        Image(painter = painterResource(R.drawable.flame),
            contentDescription = null)
        Text(
            "${item.calorie}min",
            modifier = Modifier.padding(start = 8.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color.White
        )
    }
}
@Preview
@Composable
fun RowDetailPreview(){
    val item = FoodModel()
    RowDetail(item)
}