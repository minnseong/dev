package minnseong.core.circuitbreaker;

public record ExternalApiResponse(String data, boolean fromFallback) {
}
