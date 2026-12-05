package vn.edu.hust.qlbh.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** UNIT TEST: đổi tên trường kỹ thuật sang tiếng Việt cho thông báo lỗi (D22). */
class FieldLabelsTest {

    @Test
    void translatesSimpleAndListFields() {
        assertThat(FieldLabels.label("salePrice")).isEqualTo("Giá bán");
        assertThat(FieldLabels.label("items[0].quantity")).isEqualTo("Dòng 1 – Số lượng");
        assertThat(FieldLabels.label("items[2].unitPrice")).isEqualTo("Dòng 3 – Đơn giá");
        assertThat(FieldLabels.label("khongCo")).isEqualTo("khongCo");
        assertThat(FieldLabels.label(null)).isEqualTo("Dữ liệu");
    }
}
