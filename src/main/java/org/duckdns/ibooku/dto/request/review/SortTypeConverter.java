package org.duckdns.ibooku.dto.request.review;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** 소문자로 보내던 기존 요청도 받는다. 모르는 값은 예외가 되어 400으로 응답한다. */
@Component
public class SortTypeConverter implements Converter<String, SortType> {
    @Override
    public SortType convert(String value) {
        return SortType.valueOf(value.toUpperCase(Locale.ROOT));
    }
}
