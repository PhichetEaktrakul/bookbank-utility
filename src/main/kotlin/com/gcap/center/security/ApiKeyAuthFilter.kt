package com.gcap.center.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.security.MessageDigest
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Checks the `X-API-Key` header before a request reaches the controllers.
 *
 * A servlet filter runs *before* Spring MVC picks a controller, so a request with a bad
 * key is rejected here and the controller never runs. Extending [OncePerRequestFilter]
 * guarantees it runs exactly once per request, even when the request is forwarded internally.
 *
 * @param expectedApiKey the correct key, injected from `api.header-usd.key`
 * @param protectedPathPrefix only requests under this path need a key; everything else is open
 */
class ApiKeyAuthFilter(
    private val expectedApiKey: String,
    private val protectedPathPrefix: String = "/gcenter/api/customer",
) : OncePerRequestFilter() {

    /**
     * Decides whether to SKIP the key check for this request. Returning `true` means
     * "let it through without a key"; `false` means "check the key" (see [doFilterInternal]).
     *
     * Two cases are skipped:
     *  1. OPTIONS requests — the browser's CORS preflight, which never carries custom
     *     headers like X-API-Key. Blocking it would break CORS for the real request.
     *  2. Any path outside [protectedPathPrefix] — e.g. /gcenter/api/health stays public.
     *
     * The path test is `equals` OR `startsWith("$prefix/")` rather than a plain
     * `startsWith(prefix)`, so a different route that merely begins with the same text
     * (say /gcenter/api/customerReport) is not accidentally treated as protected.
     */
    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        if (HttpMethod.OPTIONS.matches(request.method)) return true
        val path = request.requestURI
        return path != protectedPathPrefix && !path.startsWith("$protectedPathPrefix/")
    }

    /**
     * Runs only for protected requests (those [shouldNotFilter] returned `false` for),
     * and either lets the request continue or rejects it with 401.
     *
     * Compares the header against the expected key. If it is missing or wrong, it writes
     * a 401 JSON body and returns WITHOUT calling `chain.doFilter`, which stops the request
     * right here. Calling `chain.doFilter` is what hands the request on to the controller.
     *
     * [MessageDigest.isEqual] is used instead of `==` because it always compares the full
     * length instead of stopping at the first difference. A normal comparison returns faster
     * for a nearly-correct key, and an attacker can measure that timing to guess the key
     * one character at a time.
     */
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val provided = request.getHeader("X-API-Key")?.toByteArray()
        if (provided == null || !MessageDigest.isEqual(provided, expectedApiKey.toByteArray())) {
            response.status = HttpStatus.UNAUTHORIZED.value()
            response.contentType = MediaType.APPLICATION_JSON_VALUE
            response.writer.write("""{"success":false,"error":"Invalid or missing X-API-Key"}""")
            return
        }
        chain.doFilter(request, response)
    }
}
