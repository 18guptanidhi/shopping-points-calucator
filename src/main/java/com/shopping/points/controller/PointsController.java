package com.shopping.points.controller;

import com.shopping.points.model.Points;
import com.shopping.points.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class PointsController {
    @Autowired
    PointsService pointsService;

    @GetMapping(value = "/{customerId}/points/{months}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Points> getPoints(@PathVariable("customerId") Long customerId, @PathVariable("months") Long months) {
        Points customerPoints = pointsService.getPointsByCustomerId(customerId, months.intValue());
        return new ResponseEntity<>(customerPoints, HttpStatus.OK);
    }

}
