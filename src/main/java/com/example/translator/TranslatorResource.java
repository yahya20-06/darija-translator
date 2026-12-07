package com.example.translator;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/translate")
public class TranslatorResource {

    private final LlmTranslationService translationService = new LlmTranslationService();

    public static class TranslateRequest {
        private String text;
        private String sourceLang;

        public TranslateRequest() {}

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public String getSourceLang() { return sourceLang; }
        public void setSourceLang(String sourceLang) { this.sourceLang = sourceLang; }
    }

    public static class TranslateResponse {
        private String originalText;
        private String sourceLang;
        private String darijaTranslation;

        public TranslateResponse() {}

        public TranslateResponse(String originalText, String sourceLang, String darijaTranslation) {
            this.originalText = originalText;
            this.sourceLang = sourceLang;
            this.darijaTranslation = darijaTranslation;
        }

        public String getOriginalText() { return originalText; }
        public void setOriginalText(String originalText) { this.originalText = originalText; }

        public String getSourceLang() { return sourceLang; }
        public void setSourceLang(String sourceLang) { this.sourceLang = sourceLang; }

        public String getDarijaTranslation() { return darijaTranslation; }
        public void setDarijaTranslation(String darijaTranslation) { this.darijaTranslation = darijaTranslation; }
    }

    public static class ErrorResponse {
        private String error;

        public ErrorResponse() {}

        public ErrorResponse(String error) { this.error = error; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response translate(TranslateRequest request) {
        if (request == null || request.getText() == null || request.getText().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Field 'text' must not be empty."))
                    .build();
        }

        try {
            String lang = (request.getSourceLang() == null || request.getSourceLang().isBlank())
                    ? "English"
                    : request.getSourceLang().trim();
            String darija = translationService.translateToDarija(request.getText().trim(), lang);
            return Response.ok(new TranslateResponse(request.getText().trim(), lang, darija)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        }
    }
}