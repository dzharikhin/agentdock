package agentdock.acp

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

class AcpAdapterPathsTest {
    @Test
    fun `probe session dir follows the override property`() {
        val tempRoot = createTempDirectory("agent-dock-probe-dir-test")
        try {
            val override = File(tempRoot.toFile(), "probe-sessions").absolutePath
            withProbeDirProperty(override) {
                assertEquals(File(override), AcpAdapterPaths.getProbeSessionDir())
            }
        } finally {
            tempRoot.toFile().deleteRecursively()
        }
    }

    @Test
    fun `blank probe dir property falls back to the default runtime dir`() {
        withProbeDirProperty("   ") {
            assertEquals(File(AcpAdapterPaths.getBaseRuntimeDir(), "probe-sessions"), AcpAdapterPaths.getProbeSessionDir())
        }
    }

    @Test
    fun `relative probe dir property resolves to an absolute path`() = withProbeDirProperty("relative-probe-dir") {
        assertEquals(File("relative-probe-dir").absoluteFile, AcpAdapterPaths.getProbeSessionDir())
    }

    private fun withProbeDirProperty(value: String, block: () -> Unit) {
        val previous = System.getProperty("agent-dock.probe-dir.path")
        try {
            System.setProperty("agent-dock.probe-dir.path", value)
            block()
        } finally {
            if (previous == null) System.clearProperty("agent-dock.probe-dir.path")
            else System.setProperty("agent-dock.probe-dir.path", previous)
        }
    }
}
