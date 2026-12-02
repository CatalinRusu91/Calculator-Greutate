package ro.rusu.greutate.core

/** CSV with ";" separator and Romanian decimal comma, for Excel with Romanian settings. */
fun Estimate.toCsv(): String = buildList {
    add("Nr;Element;Cantitate (buc);Greutate unitară (kg);Greutate totală (kg)")
    items.forEachIndexed { i, it ->
        val desc = it.description.replace(";", ",")
        add("${i + 1};$desc;${it.quantity};${formatNumber(it.unitKg, 2)};${formatNumber(it.rowKg, 2)}")
    }
    add("TOTAL;;;;${formatNumber(totalKg, 2)}")
}.joinToString("\n")

fun Estimate.toShareText(): String = buildList {
    add("Listă greutăți")
    items.forEachIndexed { i, it ->
        add("${i + 1}. ${it.description} — ${it.quantity} buc × ${formatKg(it.unitKg)} = ${formatKg(it.rowKg)}")
    }
    add("Total: ${formatKg(totalKg)}")
}.joinToString("\n")
