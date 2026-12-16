package br.com.pixmanager.utilitarios.api.rest.mockdata;

import br.com.pixmanager.utilitarios.api.rest.mockdata.dto.request.BrCodeRequest;
import br.com.pixmanager.utilitarios.api.rest.mockdata.dto.response.BrCodeResponse;
import br.com.pixmanager.utilitarios.api.rest.mockdata.dto.response.MockAccountResponse;
import br.com.pixmanager.utilitarios.core.port.in.mockdata.QueryMockDataUseCase;
import br.com.pixmanager.utilitarios.core.port.in.qr.GenerateBrCodeUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class MockDataControllerImpl implements MockDataController {

    private final QueryMockDataUseCase mockData;
    private final GenerateBrCodeUseCase brCodes;

    public MockDataControllerImpl(QueryMockDataUseCase mockData, GenerateBrCodeUseCase brCodes) {
        this.mockData = mockData;
        this.brCodes = brCodes;
    }

    @Override
    public ResponseEntity<List<MockAccountResponse>> accounts() {
        return ResponseEntity.ok(mockData.accounts().stream().map(MockAccountResponse::of).toList());
    }

    @Override
    public ResponseEntity<MockAccountResponse> account(UUID id) {
        return ResponseEntity.ok(MockAccountResponse.of(mockData.account(id)));
    }

    @Override
    public ResponseEntity<BrCodeResponse> brCode(BrCodeRequest r) {
        return ResponseEntity.ok(new BrCodeResponse(brCodes.staticCode(r.key(), r.amount(), r.name(), r.city())));
    }
}
