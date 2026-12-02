package ro.rusu.greutate.core

/**
 * Line-based text format for local storage. First line is the format version ("v1"),
 * fields are tab-separated. Decoding returns null on any malformed input so the app
 * can fall back to defaults.
 */
object StorageCodec {
    private const val VERSION = "v1"

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

    private fun unesc(s: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                sb.append(when (s[i + 1]) { 't' -> '\t'; 'n' -> '\n'; else -> s[i + 1] })
                i += 2
            } else {
                sb.append(c); i++
            }
        }
        return sb.toString()
    }

    private fun num(s: String): Double = s.toDouble().also { require(it.isFinite()) }

    fun encodeMaterials(list: List<Material>): String =
        (listOf(VERSION) + list.map { "${esc(it.id)}\t${esc(it.name)}\t${it.densityKgM3}" }).joinToString("\n")

    fun decodeMaterials(s: String): List<Material>? = runCatching {
        val lines = s.lines().filter { it.isNotEmpty() }
        require(lines.firstOrNull() == VERSION)
        val list = lines.drop(1).map { line ->
            val f = line.split('\t')
            require(f.size == 3)
            Material(unesc(f[0]).also { require(it.isNotEmpty()) }, unesc(f[1]), num(f[2]).also { require(it > 0) })
        }
        require(list.isNotEmpty())
        require(list.map { it.id }.distinct().size == list.size)
        list
    }.getOrNull()

    fun encodeEstimate(e: Estimate): String =
        (listOf(VERSION) + e.items.map { it ->
            val dims = it.dims.entries.joinToString(",") { (k, v) -> "${k.name}=$v" }
            listOf(it.id, it.section.name, dims, it.lengthMm, esc(it.materialName), it.densityKgM3, it.quantity)
                .joinToString("\t")
        }).joinToString("\n")

    fun decodeEstimate(s: String): Estimate? = runCatching {
        val lines = s.lines().filter { it.isNotEmpty() }
        require(lines.firstOrNull() == VERSION)
        val items = lines.drop(1).map { line ->
            val f = line.split('\t')
            require(f.size == 7)
            val dims = f[2].split(',').associate { kv ->
                val (k, v) = kv.split('=').also { require(it.size == 2) }
                Dim.valueOf(k) to num(v)
            }
            EstimateItem(
                id = f[0].toLong(),
                section = SectionType.valueOf(f[1]),
                dims = dims,
                lengthMm = num(f[3]),
                materialName = unesc(f[4]),
                densityKgM3 = num(f[5]),
                quantity = f[6].toInt().also { require(it >= 1) },
            )
        }
        require(items.map { it.id }.distinct().size == items.size)
        Estimate(items)
    }.getOrNull()
}
