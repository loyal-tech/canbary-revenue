package com.adopt.revenuemanagement.mastermanagement.Area.service;


import com.adopt.revenuemanagement.mastermanagement.Area.domain.Area;
import com.adopt.revenuemanagement.mastermanagement.Area.repository.AreaRepository;
import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.MasterManagementMessages.SaveAreaSharedDataMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;

@Slf4j
@Service
public class AreaService  {
//

    @Autowired
    AreaRepository entityRepository;

//

    public String getModuleNameForLog() {
        return "[AreaService]";
    }

//@Transactional
    public void saveAreaEntity(SaveAreaSharedDataMessage message){
        try {
            Area area = new Area();
            area.setId(message.getId());
            area.setName(message.getName());
            area.setStatus(message.getStatus());
            area.setMvnoId(message.getMvnoId());
            area.setCountryId(message.getCountryId());
            area.setStateId(message.getStateId());
            area.setCityId(message.getCityId());
            area.setPincode(message.getPincode());
            area.setIsDeleted(message.getIsDeleted());

            entityRepository.save(area);
        }catch (Exception e){
            log.info("Unable to Create Area with name "+message.getName()+" :"+e.getMessage());
        }


    }
@Transactional
    public void updateAreaEntity(SaveAreaSharedDataMessage message){
        try {
            if(message.getId()!=null) {
                Area area = entityRepository.findById(message.getId()).orElse(null);
                if(area!=null) {
                    area.setName(message.getName());
                    area.setStatus(message.getStatus());
                    area.setMvnoId(message.getMvnoId());
                    area.setCountryId(message.getCountryId());
                    area.setStateId(message.getStateId());
                    area.setCityId(message.getCityId());
                    area.setPincode(message.getPincode());
                    area.setIsDeleted(message.getIsDeleted());

                    entityRepository.save(area);
                }else{
                    log.info("No Data found:");
                }
            }
        }catch (Exception e){
            log.info("Unable to Create Area with name "+message.getName()+" :"+e.getMessage());
        }



    }
//
//    @Autowired
//    private AreaRepository areaRepository;
//
//    @Autowired
//    private CountryService countryService;
//
//    @Autowired
//    private StateService stateService;
//
//    @Autowired
//    private CityService cityService;
//
//    @Autowired
//    private PincodeService pincodeService;
//
//    public GenericDataDTO getAreaByName(String name, PageRequest pageRequest) {
//        String SUBMODULE = getModuleNameForLog() + " [getPolicyByName()] ";
//        try {
//            GenericDataDTO genericDataDTO = new GenericDataDTO();
//            Page<Area> qosPolicyList = null;
//            QArea qArea = QArea.area;
//            Country country = countryService.getByName(name);
//            List<State> state = stateService.getByName(name);
//            List<City> city = cityService.getCityByName(name);
//            List<Pincode> pincode = pincodeService.findByName(name);
//            boolean flag = false;
//            BooleanExpression booleanExpression = qArea.isNotNull()
//                  //  .and(qArea.isDeleted.eq(false))
//                    .and(qArea.name.likeIgnoreCase("%" + name.trim() + "%"))
//                    .or(qArea.status.equalsIgnoreCase(name.trim()));
//            if(country != null){
//                booleanExpression = booleanExpression.or(qArea.countryId.eq(country.getId()));
//                //flag = true;
//            }
//            if(state != null && state.size() > 0){
//                //booleanExpression = booleanExpression.or(qArea.stateId.eq(state.stream().map(st->st.getId()).findAny().get()));
//                booleanExpression = booleanExpression.or(qArea.stateId.in(state.stream().map(st->st.getId()).collect(Collectors.toList())));
//            }
//            if(city != null && city.size() > 0){
//                //booleanExpression = booleanExpression.or(qArea.cityId.eq(city.getId()));
//                booleanExpression = booleanExpression.or(qArea.cityId.in(city.stream().map(st->st.getId()).collect(Collectors.toList())));
//            }
//            if(pincode != null && pincode.size() > 0){
//                //booleanExpression = booleanExpression.or(qArea.pincode.id.eq(pincode.getId()));
//                booleanExpression = booleanExpression.or(qArea.pincode.id.in(pincode.stream().map(pc->pc.getId()).collect(Collectors.toList())));
//            }
//            if(getMvnoIdFromCurrentStaff() == 1) {
//                //qosPolicyList = areaRepository.findAllByNameContainingIgnoreCaseAndIsDeletedIsFalse(name, pageRequest);
//                qosPolicyList = areaRepository.findAll(booleanExpression, pageRequest);
//            }else {
//                //qosPolicyList = areaRepository.findAllByNameContainingIgnoreCaseAndIsDeletedIsFalseAndMvnoIdIn(name, pageRequest, Arrays.asList(getMvnoIdFromCurrentStaff(), 1));
//                booleanExpression = booleanExpression.and(qArea.mvnoId.in(getMvnoIdFromCurrentStaff(), 1));
//                booleanExpression = booleanExpression.and(qArea.isDeleted.eq(false));
//                qosPolicyList = areaRepository.findAll(booleanExpression, pageRequest);
//            }
//            if (null != qosPolicyList && 0 < qosPolicyList.getSize()) {
//                makeGenericResponse(genericDataDTO, qosPolicyList);
//            }
//            return genericDataDTO;
//        } catch (Exception ex) {
//            ApplicationLogger.logger.error(SUBMODULE + ex.getMessage(), ex);
//        }
//        return null;
//    }
//
//    @Override
//    public GenericDataDTO search(List<GenericSearchModel> filterList, Integer page, Integer pageSize, String sortBy, Integer sortOrder) {
//        String SUBMODULE = getModuleNameForLog() + " [search()] ";
//        try {
//            PageRequest pageRequest = generatePageRequest(page, pageSize, sortBy, sortOrder);
//            if (null != filterList && 0 < filterList.size()) {
//                for (GenericSearchModel searchModel : filterList) {
//                    if (searchModel.getFilterColumn().trim().equalsIgnoreCase(SearchConstants.ANY)) {
//                        return getAreaByName(searchModel.getFilterValue(), pageRequest);
//                    }
//                }
//            }
//        } catch (Exception ex) {
//            ApplicationLogger.logger.error(SUBMODULE + ex.getMessage(), ex);
//        }
//        return null;
//    }
//
//    @Override
//    public void excelGenerate(Workbook workbook) throws Exception {
//        Sheet sheet = workbook.createSheet("Area");
//        createExcel(workbook, sheet, AreaDTO.class, getFields());
//    }
//
//    private Field[] getFields() throws NoSuchFieldException {
//        return new Field[]{
//                AreaDTO.class.getDeclaredField("id"),
//                AreaDTO.class.getDeclaredField("name"),
//        };
//    }
//
//    @Override
//    public void pdfGenerate(Document doc) throws Exception {
//        createPDF(doc, AreaDTO.class, getFields());
//    }
//
//    public Area getById(Long id) {
//    	return areaRepository.findById(id).get();
//    }
//
//    @Override
//    public boolean deleteVerification(Integer id)throws Exception{
//        boolean flag = false;
//        Integer count = areaRepository.deleteVerify(id);
//        if(count==0){
//            flag=true;
//        }
//        return flag;
//    }
//
//
//    public boolean duplicateVerifyAtSave(String name,Integer countryId,Integer stateId,Integer cityId,Integer pincodeId ) throws Exception {
//        boolean flag = false;
//        List mvnoIds = Arrays.asList(getMvnoIdFromCurrentStaff(), 1);
//        if (name != null) {
//        	name = name.trim();
//            Integer count;
//            if(getMvnoIdFromCurrentStaff() == 1) count =areaRepository.duplicateVerifyAtSave(name,countryId,stateId,cityId,pincodeId);
//            else count = areaRepository.duplicateVerifyAtSave(name,countryId,stateId,cityId,pincodeId, mvnoIds);
//            if (count == 0) {
//                flag = true;
//            }
//        }
//        return flag;
//    }
//
//
//    public boolean duplicateVerifyAtEdit(String name, Long id,Integer countryId,Integer stateId,Integer cityId,Integer pincodeId) throws Exception {
//        boolean flag = false;
//        List mvnoIds = Arrays.asList(getMvnoIdFromCurrentStaff(), 1);
//        if (name != null) {
//        	name = name.trim();
//            Integer count;
//            if(getMvnoIdFromCurrentStaff() == 1) count = areaRepository.duplicateVerifyAtSave(name,countryId,stateId,cityId,pincodeId);
//            else count = areaRepository.duplicateVerifyAtSave(name,countryId,stateId,cityId,pincodeId, mvnoIds);
//            if (count >= 1) {
//                Integer countEdit;
//                if(getMvnoIdFromCurrentStaff() == 1) countEdit = areaRepository.duplicateVerifyAtEdit(name,id,countryId,stateId,cityId,pincodeId);
//                else countEdit = areaRepository.duplicateVerifyAtEdit(name, id,countryId,stateId,cityId,pincodeId, mvnoIds);
//                if (countEdit == 1) {
//                    flag = true;
//                }
//            } else {
//                flag = true;
//            }
//        }
//        return flag;
//    }
//
//    @Override
//    public GenericDataDTO getListByPageAndSizeAndSortByAndOrderBy(Integer page, Integer size, String sortBy, Integer sortOrder, List<GenericSearchModel> filterList) {
//        GenericDataDTO genericDataDTO = new GenericDataDTO();
//        Page<Area> paginationList = null;
//        PageRequest pageRequest = generatePageRequest(page, size, sortBy, sortOrder);
//        if(getMvnoIdFromCurrentStaff() == 1)
//            paginationList = areaRepository.findAll(pageRequest);
//        else
//            paginationList = areaRepository.findAll(pageRequest, Arrays.asList(getMvnoIdFromCurrentStaff(), 1));
//        if (null != paginationList && 0 < paginationList.getContent().size()) {
//            makeGenericResponse(genericDataDTO, paginationList);
//        }
//        return genericDataDTO;
//    }
}
