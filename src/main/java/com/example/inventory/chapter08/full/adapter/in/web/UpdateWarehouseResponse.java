package com.example.inventory.chapter08.full.adapter.in.web;

import java.util.List;

record UpdateWarehouseResponse(String code, String name, String alias, boolean closed, List<String> zones) {
}
