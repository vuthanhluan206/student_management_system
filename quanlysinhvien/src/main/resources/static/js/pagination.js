document.addEventListener("DOMContentLoaded", function () {
    // Tự động tìm và phân trang cho các bảng có class 'table'
    const tables = document.querySelectorAll('table.table');
    tables.forEach(table => {
        // Bỏ qua các bảng nhỏ không cần thiết (như trong modal hoặc bảng lịch học dạng lưới)
        if (table.querySelector('.text-center.py-5') && table.querySelectorAll('tbody tr').length <= 1) return;
        if (table.classList.contains('no-pagination') || table.id === 'timetable-grid') return;
        
        initTablePagination(table);
    });
});

function initTablePagination(table, defaultPageSize = 10) {
    const tbody = table.querySelector('tbody');
    if (!tbody) return;

    // Tìm wrapper hoặc card cha để chèn controls bên dưới
    const cardBody = table.closest('.card-body') || table.parentNode;
    
    // Tạo container cho pagination nếu chưa có
    let controlsContainer = cardBody.querySelector('.pagination-controls-wrapper');
    if (!controlsContainer) {
        controlsContainer = document.createElement('div');
        controlsContainer.className = 'pagination-controls-wrapper d-flex flex-wrap justify-content-between align-items-center p-3 border-top bg-light';
        controlsContainer.style.gap = '15px';
        controlsContainer.style.borderBottomLeftRadius = '12px';
        controlsContainer.style.borderBottomRightRadius = '12px';
        
        // Chèn ngay sau phần tử chứa bảng (thường là .table-responsive)
        const responsiveWrapper = table.closest('.table-responsive') || table;
        responsiveWrapper.parentNode.insertBefore(controlsContainer, responsiveWrapper.nextSibling);
    }

    let currentPage = 1;
    let pageSize = defaultPageSize;

    function render() {
        // Lấy tất cả hàng thực tế (bỏ qua hàng thông báo trống)
        const rows = Array.from(tbody.querySelectorAll('tr')).filter(row => {
            const isNoDataRow = row.querySelector('td[colspan]');
            return !isNoDataRow;
        });

        const totalRows = rows.length;
        if (totalRows === 0) {
            controlsContainer.style.display = 'none';
            return;
        } else {
            controlsContainer.style.display = 'flex';
        }

        // Tính tổng số trang
        const totalPages = pageSize === 'all' ? 1 : Math.ceil(totalRows / pageSize);
        if (currentPage > totalPages) currentPage = totalPages;
        if (currentPage < 1) currentPage = 1;

        // Ẩn / Hiện các dòng dữ liệu
        rows.forEach((row, index) => {
            if (pageSize === 'all') {
                row.style.display = '';
            } else {
                const startIdx = (currentPage - 1) * pageSize;
                const endIdx = startIdx + pageSize;
                if (index >= startIdx && index < endIdx) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            }
        });

        // Tính toán chỉ số dòng đang hiển thị
        const startNum = pageSize === 'all' ? 1 : (currentPage - 1) * pageSize + 1;
        const endNum = pageSize === 'all' ? totalRows : Math.min(currentPage * pageSize, totalRows);

        // Tạo giao diện thanh điều khiển
        controlsContainer.innerHTML = `
            <div class="d-flex align-items-center gap-2 mb-2 mb-md-0">
                <span class="text-muted small">Hiển thị</span>
                <select class="form-select form-select-sm page-size-select" style="width: auto; border-radius: 6px; padding: 2px 30px 2px 10px;">
                    <option value="5" ${pageSize == 5 ? 'selected' : ''}>5</option>
                    <option value="10" ${pageSize == 10 ? 'selected' : ''}>10</option>
                    <option value="20" ${pageSize == 20 ? 'selected' : ''}>20</option>
                    <option value="50" ${pageSize == 50 ? 'selected' : ''}>50</option>
                    <option value="all" ${pageSize === 'all' ? 'selected' : ''}>Tất cả</option>
                </select>
                <span class="text-muted small">bản ghi</span>
            </div>
            
            <div class="text-muted small mb-2 mb-md-0">
                Hiển thị từ <strong>${startNum}</strong> đến <strong>${endNum}</strong> trong tổng số <strong>${totalRows}</strong> bản ghi
            </div>

            <nav>
                <ul class="pagination pagination-sm mb-0 gap-1">
                    <li class="page-item ${currentPage === 1 ? 'disabled' : ''}">
                        <a class="page-link border shadow-none prev-page-btn" href="#" style="border-radius: 6px; padding: 5px 10px; color: #495057;">
                            <i class="fa-solid fa-angle-left"></i>
                        </a>
                    </li>
                    ${renderPageNumbers(currentPage, totalPages)}
                    <li class="page-item ${currentPage === totalPages ? 'disabled' : ''}">
                        <a class="page-link border shadow-none next-page-btn" href="#" style="border-radius: 6px; padding: 5px 10px; color: #495057;">
                            <i class="fa-solid fa-angle-right"></i>
                        </a>
                    </li>
                </ul>
            </nav>
        `;

        // Đăng ký các bộ lắng nghe sự kiện
        controlsContainer.querySelector('.page-size-select').addEventListener('change', function () {
            pageSize = this.value === 'all' ? 'all' : parseInt(this.value);
            currentPage = 1;
            render();
        });

        const prevBtn = controlsContainer.querySelector('.prev-page-btn');
        if (prevBtn && currentPage > 1) {
            prevBtn.addEventListener('click', function (e) {
                e.preventDefault();
                currentPage--;
                render();
            });
        }

        const nextBtn = controlsContainer.querySelector('.next-page-btn');
        if (nextBtn && currentPage < totalPages) {
            nextBtn.addEventListener('click', function (e) {
                e.preventDefault();
                currentPage++;
                render();
            });
        }

        controlsContainer.querySelectorAll('.page-num-btn').forEach(btn => {
            btn.addEventListener('click', function (e) {
                e.preventDefault();
                currentPage = parseInt(this.getAttribute('data-page'));
                render();
            });
        });
    }

    function renderPageNumbers(current, total) {
        let html = '';
        const maxVisible = 5;
        let start = Math.max(1, current - 2);
        let end = Math.min(total, start + maxVisible - 1);

        if (end - start + 1 < maxVisible) {
            start = Math.max(1, end - maxVisible + 1);
        }

        for (let i = start; i <= end; i++) {
            const isActive = i === current;
            html += `
                <li class="page-item ${isActive ? 'active' : ''}">
                    <a class="page-link border page-num-btn" data-page="${i}" href="#" 
                       style="border-radius: 6px; padding: 5px 12px; ${isActive ? 'background-color: #0d6efd; border-color: #0d6efd; color: #fff;' : 'color: #495057; bg: #fff;'}">
                        ${i}
                    </a>
                </li>
            `;
        }
        return html;
    }

    // Khởi tạo hiển thị lần đầu
    render();

    // Sử dụng MutationObserver để tự động tái khởi động phân trang khi dữ liệu bảng thay đổi (Tìm kiếm AJAX)
    const observer = new MutationObserver(function() {
        // Tạm thời ngắt kết nối observer để tránh lặp vô hạn khi chúng ta thay đổi style.display của các hàng
        observer.disconnect();
        render();
        // Kết nối lại
        observer.observe(tbody, { childList: true });
    });
    observer.observe(tbody, { childList: true });
}
