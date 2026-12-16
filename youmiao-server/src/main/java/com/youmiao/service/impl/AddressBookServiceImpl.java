package com.youmiao.service.impl;

import com.youmiao.context.BaseContext;
import com.youmiao.entity.AddressBook;
import com.youmiao.mapper.AddressBookMapper;
import com.youmiao.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 条件查询
     *
     * @param addressBook
     * @return
     */
    public List<AddressBook> list(AddressBook addressBook) {
        return addressBookMapper.list(addressBook);
    }

    /**
     * 新增地址
     *
     * @param addressBook
     */
    @Transactional
    public void save(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        if (addressBook.getIsDefault() == null) {
            addressBook.setIsDefault(0);
        }
        // 新增时勾选「设为默认」，先清空该用户其它默认地址
        if (addressBook.getIsDefault() == 1) {
            AddressBook clear = new AddressBook();
            clear.setUserId(addressBook.getUserId());
            clear.setIsDefault(0);
            addressBookMapper.updateIsDefaultByUserId(clear);
        }
        addressBookMapper.insert(addressBook);
    }

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    public AddressBook getById(Long id) {
        AddressBook addressBook = addressBookMapper.getById(id);
        return addressBook;
    }

    /**
     * 根据id修改地址
     *
     * @param addressBook
     */
    @Transactional
    public void update(AddressBook addressBook) {
        // 编辑时勾选设为默认，需要清空其它地址的默认标记
        if (addressBook.getIsDefault() != null && addressBook.getIsDefault() == 1) {
            AddressBook clear = new AddressBook();
            clear.setUserId(BaseContext.getCurrentId());
            clear.setIsDefault(0);
            addressBookMapper.updateIsDefaultByUserId(clear);
        }
        addressBookMapper.update(addressBook);
    }

    /**
     * 设置默认地址
     *
     * @param addressBook
     */
    @Transactional
    public void setDefault(AddressBook addressBook) {
        //1、将当前用户的所有地址修改为非默认地址 update address_book set is_default = ? where user_id = ?
        addressBook.setIsDefault(0);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.updateIsDefaultByUserId(addressBook);

        //2、将当前地址改为默认地址 update address_book set is_default = ? where id = ?
        addressBook.setIsDefault(1);
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据id删除地址
     *
     * @param id
     */
    public void deleteById(Long id) {
        addressBookMapper.deleteById(id);
    }

}
