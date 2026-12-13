package lunchbox.util.ocr

import lunchbox.util.container.KtGenericContainer
import lunchbox.util.url.UrlUtil.url
import org.amshove.kluent.shouldBeEqualTo
import org.amshove.kluent.shouldContain
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.testcontainers.containers.Network
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.MountableFile
import java.io.File

@Testcontainers
class OcrClientTest {
  companion object {
    private val network = Network.newNetwork()

    @Container
    private val resourcesContainer =
      KtGenericContainer("nginxinc/nginx-unprivileged:alpine")
        .withNetwork(network)
        .withNetworkAliases("test-resources")
        .withCopyFileToContainer(MountableFile.forHostPath("src/test/resources"), "/usr/share/nginx/html")

    @Container
    private val ocrContainer =
      KtGenericContainer("container.rori.dev/lunchbox/ocr")
        .withNetwork(network)
        .withExposedPorts(OCR_PORT)

    private fun ocrServerUrl(): String = "http://${ocrContainer.host}:${ocrContainer.getMappedPort(OCR_PORT)}"
  }

  @ParameterizedTest
  @ValueSource(
    strings = [
      "menus/feldkueche/ocr/2016-10-10.jpg",
      "menus/feldkueche/ocr/2019-09-02.jpg",
    ],
  )
  fun `compare jpg OCR to saved OCR text`(file: String) {
    val ocrText =
      OcrClient(ocrServerUrl())
        .doOCR(url("http://test-resources:8080/$file"))

    ocrText shouldBeEqualTo File("src/test/resources/$file.txt").readText()
  }

  @ParameterizedTest
  @CsvSource(
    "menus/suppenkulttour/ocr/2026-08-24_VorlagePlan.png, Hähnchen-Cordon-Bleu",
    "menus/suppenkulttour/ocr/2026-10-26_Foto-22.10.26-07-52-24.png, Hühner-Graupen-Topf",
  )
  fun `return hOCR with recognized text and bounding boxes`(
    file: String,
    recognizedText: String,
  ) {
    val ocrHtml =
      OcrClient(ocrServerUrl())
        .doOCR(url("http://test-resources:8080/$file"), OcrOutputFormat.HTML_WITH_TEXT_AND_BOUNDING_BOXES)

    ocrHtml shouldContain "class='ocr_page'"
    ocrHtml shouldContain "class='ocrx_word'"
    ocrHtml shouldContain "title=\"bbox"
    ocrHtml shouldContain recognizedText
  }

  @ParameterizedTest
  @ValueSource(
    strings = [
      "menus/suppenkulttour/ocr/2026-10-19_Woechentlicher-deutscher-Cafeteria-Speiseplan.png",
      "menus/suppenkulttour/ocr/2026-10-26_Foto-22.10.26-07-52-24.png",
    ],
  )
  @Disabled
  fun `generate and save OCR text and hOCR`(file: String) {
    val ocrText =
      OcrClient(ocrServerUrl())
        .doOCR(url("http://test-resources:8080/$file"), OcrOutputFormat.PLAIN_TEXT)

    File("src/test/resources/$file.txt").apply {
      createNewFile()
      writeText(ocrText)
    }

    val ocrHtml =
      OcrClient(ocrServerUrl())
        .doOCR(url("http://test-resources:8080/$file"), OcrOutputFormat.HTML_WITH_TEXT_AND_BOUNDING_BOXES)

    File("src/test/resources/$file.html").apply {
      createNewFile()
      writeText(ocrHtml)
    }
  }
}
