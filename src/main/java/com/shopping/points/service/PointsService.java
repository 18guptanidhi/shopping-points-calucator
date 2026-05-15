package com.shopping.points.service;

import com.shopping.points.model.Points;

public interface PointsService {
    Points getPointsByCustomerId(Long customerId, int months);
}
