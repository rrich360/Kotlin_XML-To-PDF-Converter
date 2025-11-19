<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:dc="http://purl.org/dc/elements/1.1/"
                xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
                exclude-result-prefixes="rdf dc"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                xmlns:xi="http://www.w3.org/2001/XInclude">

    <xsl:output method="xml" indent="yes"/>

    <!-- root: adapt match to the root element in your S1000D XML if different -->
    <xsl:template match="/dmodule | /*[local-name() = 'dmodule']">
        <document>
            <meta>
                <title>
                    <xsl:value-of select="/*/rdf:Description/dc:title | /*/*[local-name()='rdf:Description']/*[local-name()='title']"/>
                </title>
                <date>
                    <xsl:value-of select="identAndStatusSection/dmAddress/dmAddressItems/issueDate/@day"/>
                    <xsl:text>-</xsl:text>
                    <xsl:value-of select="identAndStatusSection/dmAddress/dmAddressItems/issueDate/@month"/>
                    <xsl:text>-</xsl:text>
                    <xsl:value-of select="identAndStatusSection/dmAddress/dmAddressItems/issueDate/@year"/>
                </date>
                <identifier>
                    <xsl:value-of select="/*/rdf:Description/dc:identifier | /*/*[local-name()='rdf:Description']/*[local-name()='identifier']"/>
                </identifier>
            </meta>

            <!-- Apply templates to the content area; adjust path if your XML uses different element names -->
            <xsl:apply-templates select="content/crew/descrCrew/* | /*/*[local-name()='content']/*[local-name()='crew']/*[local-name()='descrCrew']/*"/>
        </document>
    </xsl:template>

    <xsl:template match="descrCrew/levelledPara | *[local-name()='levelledPara']">
        <xsl:choose>
            <xsl:when test="title">
                <section>
                    <heading><xsl:value-of select="title"/></heading>
                    <xsl:apply-templates select="para|warning|randomList|table|levelledPara"/>
                </section>
            </xsl:when>
            <xsl:otherwise>
                <xsl:apply-templates/>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="para">
        <para><xsl:apply-templates/></para>
    </xsl:template>

    <xsl:template match="warning">
        <warning><xsl:apply-templates select="warningAndCautionPara"/></warning>
    </xsl:template>

    <xsl:template match="randomList">
        <list>
            <xsl:for-each select="listItem">
                <item><xsl:apply-templates select="para"/></item>
            </xsl:for-each>
        </list>
    </xsl:template>

    <xsl:template match="table">
        <table>
            <title><xsl:value-of select="title"/></title>
            <xsl:for-each select="tgroup/thead/row">
                <header>
                    <xsl:for-each select="entry"><col><xsl:value-of select="para"/></col></xsl:for-each>
                </header>
            </xsl:for-each>
            <xsl:for-each select="tgroup/tbody/row">
                <row>
                    <xsl:for-each select="entry"><cell><xsl:value-of select="para"/></cell></xsl:for-each>
                </row>
            </xsl:for-each>
        </table>
    </xsl:template>

    <!-- fallback for many elements -->
    <xsl:template match="*">
        <xsl:apply-templates/>
    </xsl:template>

</xsl:stylesheet>
