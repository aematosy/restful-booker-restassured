package com.automation.booker.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class ExtentRestAssuredFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        Response response = ctx.next(requestSpec, responseSpec);

        ExtentTest test = ExtentManager.getCurrentTest();
        if (test != null) {
            String requestSummary = String.format(
                    "%s %s%nResponse Status: %s (%d ms)",
                    requestSpec.getMethod(),
                    requestSpec.getURI(),
                    response.getStatusLine(),
                    response.getTime()
            );
            test.info(MarkupHelper.createCodeBlock(requestSummary));

            Object body = requestSpec.getBody();
            if (body != null) {
                test.info("Request Body:");
                test.info(MarkupHelper.createCodeBlock(String.valueOf(body), CodeLanguage.JSON));
            }

            String responseBody = response.getBody() != null ? response.getBody().asPrettyString() : "";
            if (!responseBody.isBlank()) {
                test.info("Response Body:");
                if (response.getContentType() != null && response.getContentType().contains("json")) {
                    test.info(MarkupHelper.createCodeBlock(responseBody, CodeLanguage.JSON));
                } else {
                    test.info(MarkupHelper.createCodeBlock(responseBody));
                }
            }
        }
        return response;
    }
}
