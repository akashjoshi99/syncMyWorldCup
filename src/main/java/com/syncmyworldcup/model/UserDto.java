package com.syncmyworldcup.model;

public record UserDto(boolean authenticated, String email, String name, String pictureUrl) {}
