
package shopapi.service;

import org.springframework.stereotype.Service;
import shopapi.dao.ImageDao;
import shopapi.dao.ProductDao;
import shopapi.service.ProductService.ProductNotFoundException;

import java.sql.SQLException;
import java.util.UUID;

@Service
public class ImageService {

    private final ImageDao imageDao;
    private final ProductDao productDao;

    public ImageService(ImageDao imageDao, ProductDao productDao) {
        this.imageDao = imageDao;
        this.productDao = productDao;
    }

    public UUID create(byte[] image, UUID productId) throws SQLException {
        if (image == null || image.length == 0) {
            throw new IllegalArgumentException(
                    "Изображение не должно быть пустым"
            );
        }

        if (productId == null) {
            throw new IllegalArgumentException(
                    "ID товара обязателен"
            );
        }

        return imageDao.create(image, productId);
    }

    public byte[] findById(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID изображения обязателен");
        }

        return imageDao.findById(id)
                .orElseThrow(() -> new ImageNotFoundException(
                        "Изображение с ID " + id + " не найдено"
                ));
    }

    public byte[] findByProductId(UUID productId) throws SQLException {
        if (productId == null) {
            throw new IllegalArgumentException("ID товара обязателен");
        }

        if (productDao.findById(productId).isEmpty()) {
            throw new ProductNotFoundException(productId);
        }

        return imageDao.findByProductId(productId)
                .orElseThrow(() -> new ImageNotFoundException(
                        "У товара с ID " + productId + " нет изображения"
                ));
    }

    public void update(UUID id, byte[] newImage) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID изображения обязателен");
        }

        if (newImage == null || newImage.length == 0) {
            throw new IllegalArgumentException(
                    "Новое изображение не должно быть пустым"
            );
        }

        if (!imageDao.update(id, newImage)) {
            throw new ImageNotFoundException(
                    "Изображение с ID " + id + " не найдено"
            );
        }
    }

    public void deleteById(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("ID изображения обязателен");
        }

        if (!imageDao.deleteById(id)) {
            throw new ImageNotFoundException(
                    "Изображение с ID " + id + " не найдено"
            );
        }
    }

    public static class ImageNotFoundException extends RuntimeException {
        public ImageNotFoundException(String message) {
            super(message);
        }
    }

}
