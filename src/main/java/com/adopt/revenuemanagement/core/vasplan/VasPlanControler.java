package com.adopt.revenuemanagement.core.vasplan;

import brave.propagation.TraceContext;
import com.adopt.revenuemanagement.core.constants.APIConstants;
import com.adopt.revenuemanagement.core.constants.LogConstants;
import com.adopt.revenuemanagement.core.constants.UrlConstants;
import com.adopt.revenuemanagement.core.exceptions.CustomValidationException;
import com.adopt.revenuemanagement.core.security.spring.SpringContext;
import com.adopt.revenuemanagement.core.service.VasPlanService;
import com.adopt.revenuemanagement.core.service.prepaid.BooleanWithMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(UrlConstants.BASE_API_URL)
public class VasPlanControler {

    private static final Logger log = LoggerFactory.getLogger(VasPlanControler.class);

    @GetMapping("/checkinventoryreplacementpaidmonth")
    public ResponseEntity<Object> checkInventoryReplacementPaidMonth(@RequestParam("custId") Integer custId, HttpServletRequest req) {
        int respCode = APIConstants.FAIL;
        Map<String, Object> response = new HashMap<>();
        MDC.put("type", "FETCH");
        MDC.put(LogConstants.TRACE_ID, (String) req.getAttribute(LogConstants.TRACE_ID));

        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

        try {
            VasPlanService vasPlanService = SpringContext.getBean(VasPlanService.class);
            BooleanWithMessage result = vasPlanService.checkInventory(custId);
            respCode = APIConstants.SUCCESS;
            httpStatus = HttpStatus.OK;
            response.put("isAllowed", result.isAllowed());
            response.put(APIConstants.MESSAGE, result.getMessage());

            log.info(LogConstants.REQUEST_FROM + req.getHeader("requestFrom")
                    + LogConstants.REQUEST_FOR + "fetch VasPlan "
                    + LogConstants.LOG_STATUS + LogConstants.LOG_SUCCESS
                    + LogConstants.LOG_STATUS_CODE + respCode);

        } catch (CustomValidationException ce) {
            log.error("Validation failed: {}", ce.getMessage(), ce);
            respCode = ce.getErrCode();
            httpStatus = HttpStatus.BAD_REQUEST;
            response.put(APIConstants.ERROR_TAG, ce.getMessage());

        } catch (Exception ex) {
            log.error("Unexpected error: {}", ex.getMessage(), ex);

            respCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

            response.put(APIConstants.ERROR_TAG, "Internal Server Error");

        } finally {
            MDC.remove("type");
            MDC.remove("traceId");
            MDC.remove("spanId");
        }
        response.put("statusCode", respCode);
        return new ResponseEntity<>(response, httpStatus);
    }

}
