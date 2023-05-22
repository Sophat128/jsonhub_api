package com.example.jsonhubapi.features.filter;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FilterServiceImpl implements FilterService {
    private final FilterRepository filterRepository;

    public FilterServiceImpl(FilterRepository filterRepository) {
        this.filterRepository = filterRepository;
    }

    @Override
    public List<?> findBy(String findBy) {
        if(findBy.equalsIgnoreCase("username")){
            return filterRepository.getAllUsername();
        } else if (findBy.equalsIgnoreCase("project")) {
            return filterRepository.getAllPublicProject();
        }else{
            return null;
        }
    }
}
