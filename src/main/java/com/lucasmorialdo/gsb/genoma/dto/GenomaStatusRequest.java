package com.lucasmorialdo.gsb.genoma.dto;

import com.lucasmorialdo.gsb.genoma.StatusGenoma;

import jakarta.validation.constraints.NotNull;

public record GenomaStatusRequest (@NotNull StatusGenoma status) {

}
