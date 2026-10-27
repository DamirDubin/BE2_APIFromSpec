
package shopapi.service;

import org.springframework.stereotype.Service;
import shopapi.dao.SupplierDao;
import shopapi.dto.CreateSupplierRequest;
import shopapi.dto.SupplierResponse;
import shopapi.dto.AddressRequest;
import shopapi.mapper.SupplierMapper;
import shopapi.model.Supplier;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Service
public class SupplierService {

    private final SupplierDao supplierDao;
    private final SupplierMapper supplierMapper;

    public SupplierService(
            SupplierDao supplierDao,
            SupplierMapper supplierMapper
    ) {
        this.supplierDao = supplierDao;
        this.supplierMapper = supplierMapper;
    }

    public List<SupplierResponse> findAll() throws SQLException {
        return supplierDao.findAll()
                .stream()
                .map(supplierMapper::toResponse)
                .toList();
    }

    public SupplierResponse findById(UUID id) throws SQLException {
        Supplier supplier = supplierDao.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        return supplierMapper.toResponse(supplier);
    }

    public SupplierResponse create(
            CreateSupplierRequest request
    ) throws SQLException {
        Supplier supplier = supplierDao.create(
                request.name(),
                request.addressId(),
                request.phoneNumber()
        );

        return supplierMapper.toResponse(supplier);
    }

    public SupplierResponse updateAddress(
            UUID id,
            AddressRequest request
    ) throws SQLException {

        Supplier supplier = supplierDao.updateAddress(id, request)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        return supplierMapper.toResponse(supplier);
    }


    public void deleteById(UUID id) throws SQLException {
        boolean deleted = supplierDao.deleteById(id);

        if (!deleted) {
            throw new SupplierNotFoundException(id);
        }
    }

    public static class SupplierNotFoundException
            extends RuntimeException {

        public SupplierNotFoundException(UUID id) {
            super("Поставщик не найден: " + id);
        }
    }
}
