package com.burpdroid.feature.scanner

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun generateJson(findings: List<Finding>): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"generated_at\": \"${timestamp()}\",\n")
        sb.append("  \"tool\": \"BurpDroid\",\n")
        sb.append("  \"version\": \"0.45.0\",\n")
        sb.append("  \"total\": ${findings.size},\n")
        sb.append("  \"findings\": [\n")
        findings.forEachIndexed { idx, f ->
            sb.append("    {\n")
            sb.append("      \"id\": \"${escape(f.id)}\",\n")
            sb.append("      \"title\": \"${escape(f.title)}\",\n")
            sb.append("      \"severity\": \"${f.severity.label}\",\n")
            sb.append("      \"type\": \"${f.type.name}\",\n")
            sb.append("      \"url\": \"${escape(f.url)}\",\n")
            sb.append("      \"description\": \"${escape(f.description)}\",\n")
            sb.append("      \"evidence\": \"${escape(f.evidence)}\",\n")
            sb.append("      \"recommendation\": \"${escape(f.recommendation)}\"\n")
            sb.append("    }${if (idx < findings.size - 1) "," else ""}\n")
        }
        sb.append("  ]\n")
        sb.append("}\n")
        return sb.toString()
    }

    fun generateHtml(findings: List<Finding>): String {
        val sb = StringBuilder()
        sb.append("<!DOCTYPE html>\n<html><head><meta charset='utf-8'>")
        sb.append("<title>BurpDroid Report</title>")
        sb.append("<style>")
        sb.append("body{font-family:sans-serif;background:#0a0e13;color:#e6edf3;margin:0;padding:20px}")
        sb.append("h1{color:#00d4aa;border-bottom:2px solid #00d4aa;padding-bottom:10px}")
        sb.append("h2{color:#4ade80;margin-top:20px}")
        sb.append(".meta{color:#8b949e;font-size:12px;margin-bottom:20px}")
        sb.append(".finding{background:#141920;border-left:4px solid #00d4aa;padding:12px;margin:12px 0;border-radius:6px}")
        sb.append(".finding.critical{border-left-color:#f85149}")
        sb.append(".finding.high{border-left-color:#f85149}")
        sb.append(".finding.medium{border-left-color:#ff8a3d}")
        sb.append(".finding.low{border-left-color:#00d4aa}")
        sb.append(".finding.info{border-left-color:#8b949e}")
        sb.append(".sev{display:inline-block;padding:2px 8px;border-radius:10px;background:#1e2530;font-size:11px;font-weight:bold}")
        sb.append(".title{font-weight:bold;color:#e6edf3;font-size:14px;margin:4px 0}")
        sb.append(".detail{font-size:12px;color:#8b949e;margin:4px 0}")
        sb.append(".evidence{background:#0a0e13;padding:6px;border-radius:4px;font-family:monospace;font-size:11px;color:#00d4aa;margin:6px 0;word-break:break-all}")
        sb.append("</style></head><body>")
        sb.append("<h1>BurpDroid Scan Report</h1>")
        sb.append("<div class='meta'>Generated: ${timestamp()} · Total findings: ${findings.size}</div>")

        findings.groupBy { it.severity }.forEach { (severity, list) ->
            sb.append("<h2>${severity.label} (${list.size})</h2>")
            list.forEach { f ->
                val cls = f.severity.name.lowercase()
                sb.append("<div class='finding $cls'>")
                sb.append("<span class='sev'>${f.severity.label}</span> ")
                sb.append("<span class='detail'>${f.type.name}</span>")
                sb.append("<div class='title'>${escapeHtml(f.title)}</div>")
                sb.append("<div class='detail'>${escapeHtml(f.description)}</div>")
                if (f.evidence.isNotEmpty()) {
                    sb.append("<div class='evidence'>${escapeHtml(f.evidence)}</div>")
                }
                sb.append("<div class='detail'><b>URL:</b> ${escapeHtml(f.url)}</div>")
                sb.append("<div class='detail'><b>Fix:</b> ${escapeHtml(f.recommendation)}</div>")
                sb.append("</div>")
            }
        }
        sb.append("</body></html>")
        return sb.toString()
    }

    fun generateText(findings: List<Finding>): String {
        val sb = StringBuilder()
        sb.appendLine("BurpDroid Scan Report")
        sb.appendLine("Generated: ${timestamp()}")
        sb.appendLine("Findings: ${findings.size}")
        sb.appendLine()
        findings.sortedByDescending { it.severity.weight }.forEachIndexed { idx, f ->
            sb.appendLine("[${idx + 1}] ${f.severity.label} — ${f.title}")
            sb.appendLine("    Type: ${f.type.name}")
            sb.appendLine("    URL: ${f.url}")
            sb.appendLine("    ${f.description}")
            if (f.evidence.isNotEmpty()) {
                sb.appendLine("    Evidence: ${f.evidence}")
            }
            sb.appendLine("    Fix: ${f.recommendation}")
            sb.appendLine()
        }
        return sb.toString()
    }

    fun saveToFile(findings: List<Finding>, format: String): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val name = "burpdroid_report_${fileTimestamp()}.$format"
        val file = File(dir, name)
        val content = when (format) {
            "json" -> generateJson(findings)
            "html" -> generateHtml(findings)
            "txt" -> generateText(findings)
            else -> generateJson(findings)
        }
        file.writeText(content)
        return file
    }

    private fun timestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

    private fun fileTimestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    private fun escape(s: String): String = s
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "")

    private fun escapeHtml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
