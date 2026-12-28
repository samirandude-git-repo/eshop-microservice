package com.eshop.discount.service;

import com.eshop.discount.grpc.DiscountProtoServiceGrpc;
import net.devh.boot.grpc.server.service.GrpcService;

/** Override the rpc methods from DiscountProtoServiceImplBase here. */
@GrpcService
public class DiscountGrpcService extends DiscountProtoServiceGrpc.DiscountProtoServiceImplBase {
}
