package com.adopt.revenuemanagement.mastermanagement.State.service;

import com.adopt.revenuemanagement.core.service.AbstractService;
import com.adopt.revenuemanagement.mastermanagement.State.domian.State;
import com.adopt.revenuemanagement.mastermanagement.State.dto.StatePojo;
import com.adopt.revenuemanagement.mastermanagement.State.repository.StateRepository;
import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.MasterManagementMessages.StateSharedDataMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class StateService extends AbstractService<State, StatePojo, Integer> {

    @Autowired
    private StateRepository entityRepository;
    @Override
    protected JpaRepository<State, Integer> getRepository() {
        return entityRepository;
    }


    public void saveStateEntity(StateSharedDataMessage stateSharedDataMessage){
        try {
            State state = new State();
            state.setId(stateSharedDataMessage.getId());
            state.setName(stateSharedDataMessage.getName());
            state.setStatus(stateSharedDataMessage.getStatus());
            state.setCountry(stateSharedDataMessage.getCountry());
            state.setMvnoId(stateSharedDataMessage.getMvnoId());
            state.setIsDeleted(stateSharedDataMessage.getIsDeleted());
            state.setMvnoId(stateSharedDataMessage.getMvnoId());
            entityRepository.save(state);
        }catch (Exception e){
            log.info("Unable to Create State with name "+stateSharedDataMessage.getName()+" :"+e.getMessage());
        }


    }

    public void updateStateEntity(StateSharedDataMessage message){
        try {
            if(message.getId()!=null) {
                State state = entityRepository.findById(message.getId()).orElse(null);
                if(state!=null) {
                    state.setName(message.getName());
                    state.setStatus(message.getStatus());
                    state.setCountry(message.getCountry());
                    state.setMvnoId(message.getMvnoId());
                    state.setIsDeleted(message.getIsDeleted());
                    state.setMvnoId(message.getMvnoId());
                    entityRepository.save(state);
                }else {
                    log.info("No Data Found   ");
                }
            }
        }catch (Exception e){
            log.info("Unable to Create State with name "+message.getName()+" :"+e.getMessage());
        }


    }
}
