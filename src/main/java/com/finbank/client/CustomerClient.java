package com.finbank.client;

import com.finbank.dto.CustomerResponse;
import com.finbank.exception.CustomerNotFoundException;
import com.finbank.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@RequiredArgsConstructor
@Component
public class CustomerClient {


    private final RestTemplate restTemplate;

    public CustomerResponse getCustomerById(Long customerId)  {

          String url="http://localhost:8081/api/customers/"+customerId;

           try{

             return   restTemplate.getForObject(url,CustomerResponse.class);
           }
           catch (HttpClientErrorException.NotFound ex){

                throw  new CustomerNotFoundException("Customer not Found ");
           }
           catch (ResourceAccessException ex){

               throw  new ServiceUnavailableException("Customer Service Currently Unavailable ");
           }

         }
    }



