private static final Logger logger = LoggerFactory.getLogger(DocumentValidator.class);

public ValidationResult validate(Document doc) {
    try {
        if (doc == null) {
            // FIX: expected validation failure — log at warn, no stack trace,
            // return a proper invalid result instead of throwing+catching.
            logger.warn("Validation failed: document is null");
            return ValidationResult.invalid("Document is null");
        }
        String content = doc.extractContent();
        if (content.isEmpty()) {
            logger.warn("Validation failed: empty content");
            return ValidationResult.invalid("Empty content");
        }
        return runValidationRules(content);
    } catch (Exception e) {
        // issue 1 FIX: logger.error() replaces printStackTrace(), and this
        // block is now only reached for genuinely unexpected errors.
        logger.error("Unexpected error while validating document", e);
        // issue 2 FIX: return a failed result, never null.
        return ValidationResult.invalid("Unexpected validation error");
    }
}

public void validateBatch(List<Document> docs) {
    for (Document doc : docs) {
        try {
            ValidationResult r = validate(doc);
            if (r.isValid()) {
                // issue 3 FIX: safe now — validate() never returns null.
                saveResult(r);
            }
        } catch (Exception e) {
            // issue 4 FIX: log instead of silently swallowing.
            logger.error("Unexpected error while validating batch document {}", doc, e);
        }
    }
}