package com.distributed.veloreserve.insurance_service.grpc;

import com.distributed.veloreserve.insurance.generated.Baggage;
import com.distributed.veloreserve.insurance.generated.InsuranceRequest;
import com.distributed.veloreserve.insurance.generated.InsuranceResponse;
import com.distributed.veloreserve.insurance.generated.InsuranceServiceGrpc;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;

@Service
@GrpcService
@Slf4j
public class InsuranceServiceImpl extends InsuranceServiceGrpc.InsuranceServiceImplBase {

    @Override
    public void calculatePremium(InsuranceRequest request, StreamObserver<InsuranceResponse> streamObserver){
        log.info("Processing request for:{}", request.getUserid());
        try{
            double baggagePremium = request.getBaggageList().stream()
                    .mapToDouble(baggage -> baggage.getValue()*0.01)
                    .sum()+50;

            double medicalPremium = request.getMedicalCount()*1000;

            double delayPremium = request.getDelay1Hour()?100:0;

            log.info("Baggage Premium:{}, medical Premium:{}, delayPremium:{}", baggagePremium, medicalPremium, delayPremium);

            double insurancePremium = baggagePremium+medicalPremium+delayPremium;
            log.info("total insurance premium:{}",insurancePremium);

            InsuranceResponse insuranceResponse = InsuranceResponse.newBuilder()
                    .setPremiumAmount(insurancePremium).build();

            streamObserver.onNext(insuranceResponse);
            streamObserver.onCompleted();
        }catch (Exception e){
            log.info("Error:{} while processing request for userId:{}", e.getMessage(), request.getUserid());
            streamObserver.onError(io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}
