package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.response.ContactResponse;

public interface ContactService {

    ContactResponse viewContact(String viewerEmail, Long targetProfileId);
}
