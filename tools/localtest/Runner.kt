package localtest

import java.io.File
import java.lang.reflect.InvocationTargetException
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val root = File(args[0])
    val loader = Thread.currentThread().contextClassLoader
    var passed = 0
    var failed = 0
    root.walkTopDown()
        .filter { it.isFile && it.name.endsWith("Test.class") && !it.name.contains('$') }
        .map { it.relativeTo(root).path.removeSuffix(".class").replace(File.separatorChar, '.') }
        .sorted()
        .forEach { className ->
            val cls = loader.loadClass(className)
            cls.declaredMethods
                .filter { m -> m.annotations.any { it.annotationClass.qualifiedName == "org.junit.Test" } }
                .sortedBy { it.name }
                .forEach { m ->
                    val name = "${cls.simpleName}.${m.name}"
                    try {
                        m.invoke(cls.getDeclaredConstructor().newInstance())
                        passed++
                        println("PASS $name")
                    } catch (e: InvocationTargetException) {
                        failed++
                        println("FAIL $name: ${e.targetException}")
                    }
                }
        }
    println("$passed passed, $failed failed")
    exitProcess(if (failed == 0 && passed > 0) 0 else 1)
}
