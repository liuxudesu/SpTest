package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {

    /**
     * 新增地址
     * @param addressBook
     */
    void addAddress(AddressBook addressBook);

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    List<AddressBook> list();

    /**
     * 查询默认地址
     * @return
     */
    AddressBook queryDefaultAddressBook();

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    AddressBook queryById(Long id);

    /**
     * 设置默认地址
     * @param id
     */
    void setDefault(Long id);

    /**
     * deleteById
     * @param id
     */
    void deleteById(Long id);

    /**
     * 根据id修改地址
     * @param id
     */
    void editById(AddressBook addressBook);
}
