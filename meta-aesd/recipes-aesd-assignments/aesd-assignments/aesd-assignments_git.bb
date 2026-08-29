inherit update-rc.d module-base

# See https://git.yoctoproject.org/poky/tree/meta/files/common-licenses
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# TODO: Set this  with the path to your assignments rep.  Use ssh protocol and see lecture notes
# about how to setup ssh-agent for passwordless access
SRC_URI = "git://git@github.com/cu-ecen-aeld/assignments-3-and-later-Youssef-Essam-Salama.git;protocol=ssh;branch=master"

PV = "1.0+git${SRCPV}"
# TODO: set to reference a specific commit hash in your assignment repo
SRCREV = "4a5033a88e7dface48eb7ab555272aa9afbcdfea"

# This sets your staging directory based on WORKDIR, where WORKDIR is defined at
# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-WORKDIR
# We reference the "server" directory here to build from the "server" directory
# in your assignments repo
S = "${WORKDIR}/git/server"
S_kernel_driver = "${WORKDIR}/git/aesd-char-driver"

# TODO: Add the aesdsocket application and any other files you need to install
# See https://git.yoctoproject.org/poky/plain/meta/conf/bitbake.conf?h=kirkstone

DEPENDS += "virtual/kernel"
do_compile[depends] += "virtual/kernel:do_shared_workdir make-mod-scripts:do_compile"

PACKAGES =+ "${PN}-aesdchar"

INITSCRIPT_PACKAGES = "${PN}-aesdchar ${PN}"
INITSCRIPT_NAME:${PN}-aesdchar = "aesdchardev-start-stop"
INITSCRIPT_PARAMS:${PN}-aesdchar = "defaults 97"
INITSCRIPT_NAME:${PN} = "aesdsocket-start-stop"
INITSCRIPT_PARAMS:${PN} = "defaults 99"

FILES:${PN} += "${bindir}/aesdsocket ${sysconfdir}/init.d/aesdsocket-start-stop"
FILES:${PN}-aesdchar = "${sysconfdir}/init.d/aesdchardev-start-stop \
                        ${bindir}/aesdchar_load \
                        ${bindir}/aesdchar_unload \
                        ${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/aesdchar.ko"

# Add libgcc dependency to avoid undefined reference errors
RDEPENDS:${PN} += "libgcc ${PN}-aesdchar"

# TODO: customize these as necessary for any libraries you need for your application
# (and remove comment)
TARGET_CFLAGS += "-pthread -I${S}/api -I${S}/cfg"
TARGET_LDFLAGS += "-pthread -lrt"

do_configure () {
	:
}

do_compile () {
	oe_runmake
	unset CFLAGS CPPFLAGS CXXFLAGS LDFLAGS
	oe_runmake -C ${S_kernel_driver} \
		KERNELDIR=${STAGING_KERNEL_DIR} \
		KERNELOUT=${STAGING_KERNEL_BUILDDIR} \
		CC="${KERNEL_CC}" LD="${KERNEL_LD}" AR="${KERNEL_AR}" \
		KCFLAGS="-std=gnu11 -Wno-declaration-after-statement" \
		modules
}

do_install () {
	# TODO: Install your binaries/scripts here.
	# Be sure to install the target directory with install -d first
	# Yocto variables ${D} and ${S} are useful here, which you can read about at 
	# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-D
	# and
	# https://docs.yoctoproject.org/ref-manual/variables.html?highlight=workdir#term-S
	# See example at https://github.com/cu-ecen-aeld/ecen5013-yocto/blob/ecen5013-hello-world/meta-ecen5013/recipes-ecen5013/ecen5013-hello-world/ecen5013-hello-world_git.bb

	install -d ${D}${sysconfdir}/init.d
	install -m 0755 ${S}/aesdsocket-start-stop ${D}${sysconfdir}/init.d/
	install -m 0755 ${S_kernel_driver}/aesdchardev-start-stop ${D}${sysconfdir}/init.d/

	install -d ${D}${bindir}
	install -m 0755 ${S}/aesdsocket ${D}${bindir}/
	install -m 0755 ${S_kernel_driver}/aesdchar_load ${D}${bindir}/
	install -m 0755 ${S_kernel_driver}/aesdchar_unload ${D}${bindir}/

	install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra
	install -m 0644 ${S_kernel_driver}/aesdchar.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/
}
