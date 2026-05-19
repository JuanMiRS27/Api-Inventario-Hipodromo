package com.example.apiinventario.security.domain.port.in;

import com.example.apiinventario.security.domain.model.AccessUser;

import java.util.List;

public interface GetAccessUserUseCase {
    List<AccessUser> getAll();
}
