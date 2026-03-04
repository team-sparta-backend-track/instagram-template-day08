package com.example.instagramclone.aop;

import com.example.instagramclone.aop.util.LogMaskingUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect // 1. "나는 스프링클러(AOP 모듈)입니다!" 선언
@Component // 2. 스프링 컨테이너에 빈으로 등록
public class ApiLoggingAspect {

    // 3. Pointcut: "정확히 어느 화분에 물을 줄 건데?"
    @Around("execution(* com.example.instagramclone.controller.rest.*.*(..))")
    public Object logApi(ProceedingJoinPoint joinPoint) throws Throwable {

        // --- [Advice(전처리): 컨트롤러 실행 전] ---
        // 4. 어떤 컨트롤러의 어떤 메서드가 호출되었는지 정보 추출
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        // 파라미터 정보 추출
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        // 파라미터를 [이름=값] 형태의 예쁜 문자열로 변환 (마스킹 유틸 사용)
        String paramsString = LogMaskingUtils.buildMaskedParamsString(parameterNames, args);

        // 요청(Request) 로그 출력!
        log.info("[API 요청] {} / {} | 파라미터: [{}]", className, methodName, paramsString);

        long startTime = System.currentTimeMillis();

        // 5. 핵심: 원래 타겟(컨트롤러 메서드) 실행!
        Object result = joinPoint.proceed();

        // --- [Advice(후처리): 컨트롤러 실행 후] ---
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        // 응답(Response) 로그 및 실행 시간 출력!
        log.info("[API 응답] {} / {} (수행시간: {}ms)", className, methodName, executionTime);

        return result;
    }
}