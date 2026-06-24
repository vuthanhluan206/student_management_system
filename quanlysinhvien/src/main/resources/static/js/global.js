/* =========================================================================
   APEX STUDENT MANAGEMENT SYSTEM - RESPONSIVE LAYOUT & BRANDING OVERHAUL
   ========================================================================= */

document.addEventListener("DOMContentLoaded", function () {
    // 1. Normalize Sidebar Wrapper
    const innerSidebar = document.querySelector("header.sidebar-container");
    if (innerSidebar) {
        const parentWrapper = innerSidebar.parentElement;
        if (parentWrapper && parentWrapper !== document.body) {
            parentWrapper.classList.add("sidebar-container", "shadow");
            parentWrapper.removeAttribute("style");
            
            // Adjust inner header styles to fill wrapper
            innerSidebar.style.height = "100%";
            innerSidebar.style.width = "100%";
            innerSidebar.style.background = "transparent";
            innerSidebar.style.boxShadow = "none";
            innerSidebar.style.border = "none";
        }
    }

    // 2. Normalize Content Wrapper Margin
    const contentDivs = document.querySelectorAll("div[style*='margin-left']");
    contentDivs.forEach(div => {
        div.classList.add("main-content");
        div.style.marginLeft = "";
    });

    // 3. Inject Mobile Header if missing
    let mobileHeader = document.querySelector(".mobile-header");
    if (!mobileHeader) {
        mobileHeader = document.createElement("div");
        mobileHeader.className = "mobile-header";
        
        let systemName = "Apex Portal";
        const path = window.location.pathname;
        if (path.includes("/sinhvien")) {
            systemName = "Apex Student Portal";
        } else if (path.includes("/nhanvien")) {
            systemName = "Apex Lecturer Portal";
        } else if (path.includes("/admin")) {
            systemName = "Apex Admin Portal";
        }
        
        mobileHeader.innerHTML = `
            <span class="fw-bold tracking-wider text-uppercase small" style="letter-spacing: 0.5px;">${systemName}</span>
            <button class="mobile-toggle-btn" aria-label="Toggle Sidebar">
                <i class="fas fa-bars"></i>
            </button>
        `;
        document.body.insertBefore(mobileHeader, document.body.firstChild);
    }

    // 4. Setup Responsive Sidebar Toggle Logic
    const sidebar = document.querySelector(".sidebar-container");
    const toggleBtn = document.querySelector(".mobile-toggle-btn");
    
    if (sidebar && toggleBtn) {
        // Create backdrop element if it doesn't exist
        let backdrop = document.querySelector(".sidebar-backdrop");
        if (!backdrop) {
            backdrop = document.createElement("div");
            backdrop.className = "sidebar-backdrop";
            document.body.appendChild(backdrop);
        }

        // Toggle function
        function toggleSidebar() {
            sidebar.classList.toggle("active");
            backdrop.classList.toggle("active");
            document.body.classList.toggle("overflow-hidden");
        }

        // Open/Close on button click
        toggleBtn.addEventListener("click", function(e) {
            e.stopPropagation();
            toggleSidebar();
        });

        // Close on backdrop click
        backdrop.addEventListener("click", toggleSidebar);

        // Close when clicking links inside sidebar on mobile
        const sidebarLinks = sidebar.querySelectorAll("a, button");
        sidebarLinks.forEach(link => {
            link.addEventListener("click", function () {
                if (sidebar.classList.contains("active")) {
                    toggleSidebar();
                }
            });
        });
    }
});

