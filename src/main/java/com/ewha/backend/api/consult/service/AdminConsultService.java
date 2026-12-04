package com.ewha.backend.api.consult.service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend.api.admin.service.AdminLogService;
import com.ewha.backend.api.consult.dto.request.UpdateConsultReq;
import com.ewha.backend.api.consult.dto.response.GetAdminConsultListRes;
import com.ewha.backend.api.consult.dto.response.GetAdminConsultRes;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;
import com.ewha.backend.entity.consult.repository.ConsultQueryRepository;
import com.ewha.backend.entity.consult.repository.ConsultRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminConsultService {

    private final ConsultRepository      consultRepository;
    private final ConsultQueryRepository consultQueryRepository;
    private final AdminLogService        adminLogService;

    public Page<GetAdminConsultListRes> searchConsults(ConsultStatus status, Country country, Pageable pageable) {
        return consultQueryRepository.search(null, status, country, pageable).map(GetAdminConsultListRes::from);
    }

    // 조회 기록을 저장하므로 쓰기 트랜잭션
    @Transactional
    public GetAdminConsultRes getConsult(long id) {
        Consult consult = consultRepository.getById(id);
        adminLogService.record(AdminAction.CONSULT_READ, id);
        return GetAdminConsultRes.from(consult);
    }

    @Transactional
    public void updateConsult(long id, UpdateConsultReq req) {
        Consult consult = consultRepository.getById(id);
        if (req.status() != null) {
            consult.changeStatus(req.status());
        }
        if (req.adminMemo() != null) {
            consult.writeMemo(req.adminMemo());
        }
        adminLogService.record(AdminAction.CONSULT_UPDATE, id);
    }

    @Transactional
    public void deleteConsult(long id) {
        consultRepository.delete(consultRepository.getById(id));
        adminLogService.record(AdminAction.CONSULT_DELETE, id);
    }
}
