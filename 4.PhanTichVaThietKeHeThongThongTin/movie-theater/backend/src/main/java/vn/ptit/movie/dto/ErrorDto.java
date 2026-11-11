package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record ErrorDto(
    String code, String message, Map<String, String> fieldErrors, String requestId) {}
