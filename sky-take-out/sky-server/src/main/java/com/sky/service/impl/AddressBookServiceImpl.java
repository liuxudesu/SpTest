package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 新增地址
     * @param addressBook
     */
    @Override
    public void addAddress(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        //判断当前用户是否为第一次新增地址
        List<AddressBook> list = addressBookMapper.list(addressBook);
        addressBook.setIsDefault(StatusConstant.DISABLE);
        addressBookMapper.insert(addressBook);
        if(list.size() == 0){
            //获取当前用户的id
            Long id = addressBook.getId();
            //设置为默认地址
            addressBook.setIsDefault(StatusConstant.ENABLE);
            addressBookMapper.update(addressBook);
        }
    }

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    @Override
    public List<AddressBook> list() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        return addressBookMapper.list(addressBook);
    }

    /**
     * 查询默认地址
     * @return
     */
    @Override
    public AddressBook queryDefaultAddressBook() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(StatusConstant.ENABLE);
        List<AddressBook> list = addressBookMapper.list(addressBook);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @Override
    public AddressBook queryById(Long id) {
        return addressBookMapper.queryById(id);
    }

    /**
     * 设置默认地址
     * @param id
     */
    @Override
    public void setDefault(Long id) {
        //查询默认地址
        AddressBook defaultAddressBook =  queryDefaultAddressBook();
        if (defaultAddressBook != null) {
            defaultAddressBook.setIsDefault(StatusConstant.DISABLE);
            //原默认地址取消默认
            addressBookMapper.update(defaultAddressBook);
        }
        AddressBook addressBook = new AddressBook();
        addressBook.setIsDefault(StatusConstant.ENABLE);
        addressBook.setId(id);
        //根据当前地址id设置默认
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据id删除地址
     * @param id
     */
    @Override
    public void deleteById(Long id) {
        //先删除
        addressBookMapper.deleteById(id);
        //再判断是否还有默认地址
        AddressBook defaultAddressBook =  queryDefaultAddressBook();
        //无默认地址则准备设置新默认地址
        if (defaultAddressBook == null){
            List<AddressBook> rest = list();
            //当前剩余地址不为空则取剩余第一个地址为默认地址,否则什么也不做
            if (rest != null && !rest.isEmpty()){
                Long newDefaultId = rest.get(0).getId();
                setDefault(newDefaultId);
            }
        }
    }

    /**
     * 根据id修改地址
     * @param addressBook
     */
    @Override
    public void editById(AddressBook addressBook) {
        addressBookMapper.update(addressBook);
    }

}
