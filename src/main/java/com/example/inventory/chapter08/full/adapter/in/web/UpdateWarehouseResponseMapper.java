package com.example.inventory.chapter08.full.adapter.in.web;

import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.ReportingPolicy;

/** 구현은 컴파일할 때 MapStruct가 만든다. 응답에 채우지 못한 필드가 있으면 컴파일이 실패한다. */
@Mapper(componentModel = ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
interface UpdateWarehouseResponseMapper {

    @Mapping(target = "code", source = "id.value")
    UpdateWarehouseResponse toResponse(UpdateWarehouseResult result);
}
