package com.incomer.budget.exceptions;

import com.incomer.budget.dto.exception.ExceptionDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class AppExceptionHandlerTest {

    private final AppExceptionHandler handler = new AppExceptionHandler();

    @Test
    void unexpectedErrorsGetAGenericMessageAndAreLoggedInFull(CapturedOutput output) {
        Exception ex = new IllegalStateException("Internal detail", new IOException("Disk is full"));

        ResponseEntity<ExceptionDto> response = handler.handleAll(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().errorCode()).isZero();
        assertThat(response.getBody().message())
                .isEqualTo("Something went wrong on our side. Please try again later.");
        assertThat(output.getAll())
                .contains("java.lang.IllegalStateException: Internal detail")
                .contains("Caused by: java.io.IOException: Disk is full")
                .contains("at com.incomer.budget.exceptions.AppExceptionHandlerTest");
    }

    @Test
    void appExceptionsKeepTheirMessageAndAreNotLogged(CapturedOutput output) {
        ResponseEntity<ExceptionDto> response = handler.handleAppException(
                new AppException("Transaction with ID: 7 not found", HttpStatus.NOT_FOUND, 4045));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().errorCode()).isEqualTo(4045);
        assertThat(response.getBody().message()).isEqualTo("Transaction with ID: 7 not found");
        assertThat(output.getAll()).doesNotContain("Transaction with ID: 7 not found");
    }

    // No endpoint has a required query parameter any more, so this cannot be reached through MockMvc
    @Test
    void aMissingParameterIsNamed() {
        ResponseEntity<ExceptionDto> response = handler.handleMissingParameter(
                new MissingServletRequestParameterException("month", "String"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().errorCode()).isEqualTo(4004);
        assertThat(response.getBody().message()).isEqualTo("Required parameter 'month' is missing");
    }
}
