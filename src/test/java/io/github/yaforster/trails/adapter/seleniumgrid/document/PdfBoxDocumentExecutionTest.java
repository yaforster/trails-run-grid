package io.github.yaforster.trails.adapter.seleniumgrid.document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.yaforster.trails.core.test.FileData;
import io.github.yaforster.trails.core.test.action.document.DocumentTextExtractionException;
import io.github.yaforster.trails.core.test.action.document.PdfVisualProof;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;
import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PdfBoxDocumentExecutionTest {

    @Test
    @DisplayName("Recognize PDF by header when filename is missing")
    void shouldRecognizePdfByHeader_whenFilenameIsMissing() {
        FileData file = new FileData("%PDF-document".getBytes(StandardCharsets.US_ASCII), null);

        assertThat(new PdfBoxDocumentExecution().isPdf(file)).isTrue();
    }

    @Test
    @DisplayName("Extract text from a PDF whose filename does not have an extension")
    void shouldExtractTextFromAPdfWhoseFilenameDoesNotHaveAnExtension() throws Exception {
        PdfBoxDocumentExecution documents = new PdfBoxDocumentExecution();

        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            List<String> pageTexts = List.of("Invoice total 42");
            for (String text : pageTexts) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(PDType1Font.HELVETICA, 12);
                    stream.newLineAtOffset(72, 720);
                    stream.showText(text);
                    stream.endText();
                }
            }
            document.save(output);
            pdf = output.toByteArray();
        }
        FileData file = new FileData(pdf, "download");
        String text = documents.extract(file)
                               .text();

        assertThat(text.trim()).isEqualTo("Invoice total 42");
    }

    @Test
    @DisplayName("Render first matching page when text matches ignoring whitespace and case")
    void shouldRenderFirstMatchingPage_whenTextMatchesIgnoringWhitespaceAndCase() throws Exception {
        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            List<String> pageTexts = List.of("Cover", "Invoice total 42", "Invoice total 42");
            for (String text : pageTexts) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(PDType1Font.HELVETICA, 12);
                    stream.newLineAtOffset(72, 720);
                    stream.showText(text);
                    stream.endText();
                }
            }
            document.save(output);
            pdf = output.toByteArray();
        }
        FileData file = new FileData(pdf, "invoice.pdf");

        PdfVisualProof proof = new PdfBoxDocumentExecution().renderPdfProof(file, "INVOICEtotal42", false)
                                                            .orElseThrow();

        assertThat(proof.pageNumber()).isEqualTo(2);
    }

    @Test
    @DisplayName("Return PNG at configured resolution when rendering proof")
    void shouldReturnPngAtConfiguredResolution_whenRenderingProof() throws Exception {
        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            List<String> pageTexts = List.of("Invoice total 42");
            for (String text : pageTexts) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(PDType1Font.HELVETICA, 12);
                    stream.newLineAtOffset(72, 720);
                    stream.showText(text);
                    stream.endText();
                }
            }
            document.save(output);
            pdf = output.toByteArray();
        }
        FileData file = new FileData(pdf, "invoice.pdf");
        PdfVisualProof proof = new PdfBoxDocumentExecution().renderPdfProof(file, "total", true)
                                                            .orElseThrow();

        byte[] imageBytes = Base64.getDecoder()
                                  .decode(proof.pageImageBase64());
        ByteArrayInputStream imageStream = new ByteArrayInputStream(imageBytes);
        BufferedImage image = ImageIO.read(imageStream);

        assertThat(image).extracting(BufferedImage::getWidth, BufferedImage::getHeight)
                         .containsExactly(1275, 1649);
    }

    @Test
    @DisplayName("Return no proof when case-sensitive text does not match")
    void shouldReturnNoProof_whenCaseSensitiveTextDoesNotMatch() throws Exception {
        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            List<String> pageTexts = List.of("Invoice total 42");
            for (String text : pageTexts) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(PDType1Font.HELVETICA, 12);
                    stream.newLineAtOffset(72, 720);
                    stream.showText(text);
                    stream.endText();
                }
            }
            document.save(output);
            pdf = output.toByteArray();
        }
        FileData file = new FileData(pdf, "invoice.pdf");

        assertThat(new PdfBoxDocumentExecution().renderPdfProof(file, "INVOICE", true)).isEmpty();
    }

    @Test
    @DisplayName("Reject malformed PDF when extracting text")
    void shouldRejectMalformedPdf_whenExtractingText() {
        FileData file = new FileData("%PDF-invalid".getBytes(StandardCharsets.US_ASCII), "invoice.pdf");

        assertThatThrownBy(
                () -> new PdfBoxDocumentExecution().extract(file)).isInstanceOf(DocumentTextExtractionException.class)
                                                                  .hasMessage("The PDF document could not be parsed.");
    }

}
