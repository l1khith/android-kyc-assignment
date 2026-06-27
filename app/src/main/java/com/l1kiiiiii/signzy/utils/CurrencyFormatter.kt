package com.l1kiiiiii.signzy.utils

object CurrencyFormatter {
    fun formatIndianRupees(amount: Double): String {
        val longVal = amount.toLong()
        val str = longVal.toString()
        val len = str.length
        
        return if (len <= 3) {
            "₹$str"
        } else {
            val lastThree = str.substring(len - 3)
            val remaining = str.substring(0, len - 3)
            
            val sb = StringBuilder()
            var i = remaining.length
            while (i > 0) {
                if (sb.isNotEmpty()) {
                    sb.insert(0, ",")
                }
                val start = maxOf(0, i - 2)
                sb.insert(0, remaining.substring(start, i))
                i -= 2
            }
            "₹$sb,$lastThree"
        }
    }
}
