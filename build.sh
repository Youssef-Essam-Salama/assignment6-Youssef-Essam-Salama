#!/bin/bash
# Script to build image for qemu.
# Author: Siddhant Jajoo.

git submodule init
git submodule sync
git submodule update

# local.conf won't exist until this step on first execution
source poky/oe-init-build-env

CONFLINE="MACHINE = \"qemuarm64\""

cat conf/local.conf | grep "${CONFLINE}" > /dev/null
local_conf_info=$?

if [ $local_conf_info -ne 0 ];then
	echo "Append ${CONFLINE} in the local.conf file"
	echo ${CONFLINE} >> conf/local.conf
	
else
	echo "${CONFLINE} already exists in the local.conf file"
fi

YOCTO_CACHE="${HOME}/.yocto-cache"
mkdir -p "${YOCTO_CACHE}/downloads" "${YOCTO_CACHE}/sstate-cache"

append_local_conf_line() {
	local line="$1"
	if grep -Fqx "${line}" conf/local.conf; then
		echo "${line} already exists in the local.conf file"
	else
		echo "Append ${line} in the local.conf file"
		echo "${line}" >> conf/local.conf
	fi
}

append_local_conf_line "DL_DIR ?= \"${YOCTO_CACHE}/downloads\""
append_local_conf_line "SSTATE_DIR ?= \"${YOCTO_CACHE}/sstate-cache\""

bitbake-layers show-layers | grep "meta-aesd" > /dev/null
layer_info=$?

if [ $layer_info -ne 0 ];then
	echo "Adding meta-aesd layer"
	bitbake-layers add-layer ../meta-aesd
else
	echo "meta-aesd layer already exists"
fi

set -e
bitbake core-image-aesd
